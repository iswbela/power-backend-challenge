# Architecture Decision Records (ADR)

Este diretório registra as decisões arquiteturais significativas tomadas no projeto.
As justificativas completas estão documentadas no README.md raiz.

## ADR-001: Comunicação entre serviços

- **CRM → SIGN**: REST síncrono via `RestClient`
- **SIGN → CRM**: Webhook HTTP assíncrono via `@Async`

## ADR-002: Controle de concorrência

- Optimistic Locking com `@Version` nas entidades `Contract` e `Proposal`

## ADR-003: Auditoria resiliente

- `AuditService` com `Propagation.REQUIRES_NEW` para garantir persistência de eventos independentemente de rollbacks

## ADR-004: Schema management

- Flyway com `ddl-auto: validate` — o schema é imutável em runtime

## ADR-005: Identificadores

- PKs internas BIGINT + UUIDs externos expostos na API
