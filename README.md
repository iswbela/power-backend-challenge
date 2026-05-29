# Power Proposal Platform

Plataforma de **Propostas e Assinatura Digital** — desafio técnico nível Pleno/Sênior.

Monorepo com dois microsserviços Spring Boot independentes que se comunicam em diferentes modelos conforme a natureza de cada operação.

---

## Visão Geral da Arquitetura

```
┌─────────────────────────────────────────────────────────────────┐
│                      Docker Network (power-net)                 │
│                                                                 │
│  ┌──────────────────┐   REST síncrono   ┌──────────────────┐   │
│  │   CRM Service    │ ─────────────────▶│  SIGN Service    │   │
│  │   :8080          │  POST /contracts  │  :8081           │   │
│  │                  │                   │                  │   │
│  │  Proposals       │◀─ ─ ─ ─ ─ ─ ─ ─ ─│  Contracts       │   │
│  │  ProposalItems   │  Webhook @Async   │  Participants    │   │
│  │                  │  (HTTP callback)  │  ContractEvents  │   │
│  └────────┬─────────┘                   └────────┬─────────┘   │
│           │                                      │             │
│     ┌─────▼─────┐                         ┌──────▼──────┐     │
│     │  crm-db   │                         │   sign-db   │     │
│     │  MySQL    │                         │   MySQL     │     │
│     │  :3306    │                         │   :3307     │     │
│     └───────────┘                         └─────────────┘     │
└─────────────────────────────────────────────────────────────────┘
```

---

## Decisões Arquiteturais

### 1. Comunicação entre serviços

**CRM → SIGN: REST síncrono**

O CRM chama o SIGN via `RestClient` do Spring 6 para criar um contrato a partir de uma proposta aprovada. A escolha por comunicação síncrona aqui é deliberada: o CRM precisa do `contractId` retornado imediatamente para associá-lo à proposta. Uma operação fire-and-forget não serviria porque o estado resultante (o vínculo entre proposta e contrato) precisa ser commitado atomicamente na mesma transação do CRM.

**SIGN → CRM: Webhook HTTP assíncrono com `@Async`**

Quando o contrato é finalizado ou cancelado, o SIGN precisa notificar o CRM, mas **não deve bloquear** a transação de assinatura aguardando a resposta. O `@Async` desacopla a notificação do fluxo principal:

- A transação do SIGN é commitada antes da chamada HTTP ao CRM.
- Falhas na comunicação com o CRM não revertem operações no SIGN.
- O CRM recebe a notificação de forma eventual, tolerando latência.

Essa combinação (síncrono na criação, assíncrono no retorno) é um padrão maduro para integração de microsserviços sem a complexidade operacional de brokers de mensagens.

---

### 2. Controle de concorrência: Lock Otimista

A entidade `Contract` possui `@Version`, que habilita o **Optimistic Locking** do JPA. Em um cenário de alto volume com múltiplas requisições simultâneas de assinatura sobre o mesmo contrato, apenas uma thread consegue avançar o fluxo. As demais recebem `ObjectOptimisticLockingFailureException`, mapeada para HTTP 409 (Conflict), sinalizando ao cliente para tentar novamente.

**Por que não Pessimistic Locking?**  
Locks pessimistas (SELECT FOR UPDATE) são apropriados para contenção alta em uma janela curta de tempo, mas em sistemas distribuídos com múltiplas réplicas, bloqueios de banco de dados viram gargalo e ponto único de falha. O lock otimista escala horizontalmente e é mais resiliente a falhas de conectividade.

---

### 3. Auditoria resiliente com `REQUIRES_NEW`

O `AuditService` persiste cada evento em sua própria transação independente (`Propagation.REQUIRES_NEW`). Isso garante que **eventos de auditoria sobrevivam a rollbacks da transação principal**.

**Cenário real que isso resolve:** imagine que o participante assina com sucesso, o evento é auditado, e então a atualização do `currentOrder` falha por alguma razão. Sem `REQUIRES_NEW`, a auditoria seria perdida junto com o rollback. Com `REQUIRES_NEW`, o evento `PARTICIPANT_SIGNED` permanece no banco, permitindo diagnóstico preciso e reconciliação.

---

### 4. Banco de dados por serviço

Cada serviço possui seu próprio banco MySQL isolado, sem compartilhamento de tabelas ou schemas. Isso garante:

- Autonomia de deploy (cada serviço pode evoluir seu schema independentemente).
- Ausência de acoplamento via banco de dados.
- Isolamento de falhas (problema no `sign-db` não afeta o `crm-db`).

---

### 5. Flyway para evolução de schema

Todas as alterações de banco são versionadas via Flyway. O DDL-auto do Hibernate está como `validate` (não `create` ou `update`), o que significa que o schema é controlado exclusivamente pelo Flyway. Isso previne drift silencioso de schema em ambientes de produção.

---

### 6. Identificadores públicos vs. PKs internas

Todas as entidades possuem:
- **PK interna** (`BIGINT AUTO_INCREMENT`): usada em joins e índices — eficiente, opaca ao cliente.
- **External ID** (`UUID`): exposto na API — previne enumeração sequencial e desacopla o cliente da implementação interna.

---

## Estrutura do Monorepo

```
power-proposal-platform/
├── crm-service/                          # Microsserviço de Propostas
│   ├── src/main/java/com/power/crm/
│   │   ├── config/                       # OpenAPI, Async, RestClient, ExceptionHandler
│   │   ├── controller/
│   │   │   ├── ProposalController.java
│   │   │   └── dto/                      # Request/Response records
│   │   ├── domain/
│   │   │   ├── model/                    # Proposal, ProposalItem
│   │   │   ├── enums/                    # ProposalStatus
│   │   │   └── exception/               # Exceções de domínio
│   │   ├── mapper/                       # ProposalMapper (MapStruct)
│   │   ├── repository/                   # JPA Repositories
│   │   ├── service/                      # ProposalService
│   │   └── client/                       # SignClient (REST síncrono → SIGN)
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/V1__create_proposal_tables.sql
│   ├── Dockerfile
│   └── pom.xml
│
├── sign-service/                         # Microsserviço de Contratos/Assinaturas
│   ├── src/main/java/com/power/sign/
│   │   ├── config/                       # OpenAPI, Async, RestClient, ExceptionHandler
│   │   ├── controller/
│   │   │   ├── ContractController.java
│   │   │   └── dto/                      # Request/Response records
│   │   ├── domain/
│   │   │   ├── model/                    # Contract, Participant, ContractEvent
│   │   │   ├── enums/                    # ContractStatus, ParticipantStatus, EventType
│   │   │   └── exception/               # Exceções de domínio
│   │   ├── mapper/                       # ContractMapper (MapStruct)
│   │   ├── audit/                        # AuditService (REQUIRES_NEW)
│   │   ├── workflow/                     # SignatureWorkflowService
│   │   ├── repository/                   # JPA Repositories
│   │   └── service/                      # ContractService, WebhookService (@Async)
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/V1__create_contract_tables.sql
│   ├── Dockerfile
│   └── pom.xml
│
├── docs/                                 # Diagramas e documentação adicional
├── infra/                                # Scripts de infraestrutura (futuro)
├── docker-compose.yml
├── pom.xml                               # Parent POM (BOM centralizado)
└── README.md
```

---

## Domínio e Fluxo de Negócio

### Fluxo completo

```
[CRM] Criar Proposta (DRAFT)
      → Adicionar Itens
      → Submeter para revisão (PENDING_REVIEW)
      → Aprovar (APPROVED)
      → Enviar ao SIGN com lista de participantes (CONTRACT_SENT)
           ↓ REST síncrono
[SIGN] Criar Contrato (PENDING → IN_PROGRESS)
       → Notificar Participante 1 (ordem 1)
       → Participante 1 Assina → Notificar Participante 2
       → ...
       → Participante N Assina → COMPLETED
            ↓ Webhook @Async
[CRM]  Proposta → CONTRACT_SIGNED

       OU

       → Qualquer participante Recusa → CANCELLED
            ↓ Webhook @Async
[CRM]  Proposta → CONTRACT_CANCELLED
```

### Regras de assinatura sequencial

- O campo `currentOrder` no `Contract` controla quem deve assinar.
- Apenas o `Participant` com `signatureOrder == currentOrder` pode assinar.
- Após cada assinatura, `currentOrder` avança para o próximo participante.
- Qualquer recusa cancela imediatamente todo o fluxo.
- Conclusão ocorre somente quando **todos** os participantes assinaram.
- O `@Version` na entidade `Contract` garante que operações concorrentes de assinatura sejam serializada corretamente.

---

## Como subir o ambiente

### Pré-requisitos

- Docker 24+
- Docker Compose 2+
- Java 17+ e Maven 3.9+ (para desenvolvimento local)

### Subindo com Docker Compose

```bash
# Na raiz do projeto
docker compose up --build
```

Isso irá:
1. Construir as imagens Docker de ambos os serviços (multi-stage build).
2. Subir os dois bancos MySQL com health checks.
3. Aguardar os bancos estarem prontos antes de iniciar os serviços.
4. Executar as migrations Flyway automaticamente.

### Acessando as APIs

| Serviço | Swagger UI | API Base |
|---------|-----------|---------|
| CRM | http://localhost:8080/api/swagger-ui.html | http://localhost:8080/api |
| SIGN | http://localhost:8081/api/swagger-ui.html | http://localhost:8081/api |

### Desenvolvimento local (sem Docker)

```bash
# Subir apenas os bancos
docker compose up crm-db sign-db -d

# Rodar o CRM (terminal 1)
cd crm-service
mvn spring-boot:run

# Rodar o SIGN (terminal 2)
cd sign-service
mvn spring-boot:run
```

### Build e testes

```bash
# Compilar tudo (na raiz do monorepo)
mvn clean package -DskipTests

# Rodar testes
mvn test
```

---

## Endpoints principais

### CRM Service (`http://localhost:8080/api`)

| Método | Endpoint | Descrição |
|--------|---------|---------|
| `POST` | `/proposals` | Criar proposta |
| `GET` | `/proposals` | Listar propostas (paginado) |
| `GET` | `/proposals/{id}` | Buscar proposta com itens |
| `POST` | `/proposals/{id}/items` | Adicionar item |
| `DELETE` | `/proposals/{id}/items/{itemId}` | Remover item |
| `POST` | `/proposals/{id}/submit` | Submeter para revisão |
| `POST` | `/proposals/{id}/approve` | Aprovar proposta |
| `POST` | `/proposals/{id}/reject` | Rejeitar proposta |
| `POST` | `/proposals/{id}/send-to-sign` | Enviar ao SIGN com participantes |
| `POST` | `/proposals/callbacks/contract-status` | Callback interno do SIGN (webhook) |

### SIGN Service (`http://localhost:8081/api`)

| Método | Endpoint | Descrição |
|--------|---------|---------|
| `POST` | `/contracts` | Criar contrato (chamado pelo CRM) |
| `GET` | `/contracts` | Listar contratos (paginado) |
| `GET` | `/contracts/{id}` | Buscar contrato com participantes |
| `GET` | `/contracts/{id}/events` | Histórico completo de auditoria |
| `POST` | `/contracts/{id}/sign` | Participante assina o contrato |
| `POST` | `/contracts/{id}/reject` | Participante recusa a assinatura |

---

## Exemplo de uso (fluxo completo)

```bash
# 1. Criar proposta
POST /api/proposals
{
  "title": "Proposta de Desenvolvimento",
  "customerName": "Empresa ACME",
  "customerEmail": "contato@acme.com",
  "items": [
    { "description": "Sprint de desenvolvimento", "quantity": 4, "unitPrice": 15000.00 }
  ]
}

# 2. Submeter para revisão
POST /api/proposals/{id}/submit

# 3. Aprovar
POST /api/proposals/{id}/approve

# 4. Enviar ao SIGN (com participantes ordenados)
POST /api/proposals/{id}/send-to-sign
[
  { "name": "João Silva", "email": "joao@acme.com", "signatureOrder": 1 },
  { "name": "Maria Santos", "email": "maria@acme.com", "signatureOrder": 2 }
]

# 5. João assina
POST /api/contracts/{contractId}/sign
{ "participantEmail": "joao@acme.com" }

# 6. Maria assina → contrato COMPLETED + webhook dispara ao CRM
POST /api/contracts/{contractId}/sign
{ "participantEmail": "maria@acme.com" }

# 7. Consultar histórico de auditoria
GET /api/contracts/{contractId}/events
```

---

## Tradeoffs e Decisões Conscientes

| Decisão | Alternativa | Por que esta escolha |
|---------|-------------|---------------------|
| REST síncrono CRM→SIGN | Kafka/RabbitMQ | Simplicidade operacional; o CRM precisa do `contractId` imediatamente |
| Webhook HTTP assíncrono SIGN→CRM | Polling / Kafka | Baixo acoplamento sem broker; `@Async` nativo do Spring |
| Lock Otimista (`@Version`) | Lock Pessimista | Escala horizontalmente; sem deadlocks; adequado para contenção moderada |
| `REQUIRES_NEW` na auditoria | Mesma transação | Rastreabilidade garantida mesmo em falhas parciais |
| UUID externo + PK interna BIGINT | UUID como PK | Performance em joins; segurança contra enumeração |
| `ProblemDetail` (RFC 7807) | DTO customizado de erro | Padrão HTTP moderno nativo no Spring 6 |
| MapStruct | ModelMapper / manual | Code generation em compile-time; zero reflexão; type-safe |
| Flyway com `ddl-auto: validate` | `ddl-auto: update` | Controle explícito do schema; seguro em produção |
| Dois bancos MySQL isolados | Schema compartilhado | Autonomia de deploy; desacoplamento real entre serviços |
| `RestClient` (Spring 6) | `RestTemplate` / Feign | API moderna e fluente; substituto oficial do RestTemplate |

---

## Possíveis evoluções (fora do escopo atual)

- **Outbox Pattern**: persistir notificações de webhook em tabela `outbox` com job de retentativa, garantindo entrega pelo menos uma vez sem broker de mensagens.
- **Circuit Breaker**: adicionar Resilience4j no `SignClient` para evitar cascata de falhas quando o SIGN está indisponível.
- **Autenticação inter-serviços**: API Key ou mTLS nos endpoints de comunicação interna.
- **Observabilidade**: Micrometer + Prometheus + Grafana para métricas de negócio e infraestrutura.
- **Paginação por cursor**: substituir offset-based por cursor-based para listas com muitos registros.
- **Idempotência no webhook**: chave de idempotência no callback para tolerar retentativas duplas.
