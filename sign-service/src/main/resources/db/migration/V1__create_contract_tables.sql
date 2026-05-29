-- =============================================================================
-- V1 – Estrutura inicial do SIGN Service
-- Contratos, participantes e auditoria de eventos
-- =============================================================================

CREATE TABLE contracts (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    external_id   VARCHAR(36)     NOT NULL,           -- UUID público
    proposal_id   VARCHAR(36)     NOT NULL,           -- Referência ao CRM
    title         VARCHAR(255)    NOT NULL,
    customer_name VARCHAR(255)    NOT NULL,
    customer_email VARCHAR(255)   NOT NULL,
    total_amount  DECIMAL(15, 2)  NOT NULL,
    status        VARCHAR(50)     NOT NULL DEFAULT 'PENDING',
    current_order INT             NOT NULL DEFAULT 1, -- Ordem do próximo assinante
    version       BIGINT          NOT NULL DEFAULT 0, -- Optimistic locking
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_contracts PRIMARY KEY (id),
    CONSTRAINT uq_contracts_external_id UNIQUE (external_id),
    CONSTRAINT uq_contracts_proposal_id UNIQUE (proposal_id),
    CONSTRAINT chk_contracts_status CHECK (status IN (
        'PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'
    ))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE participants (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    contract_id      BIGINT       NOT NULL,
    name             VARCHAR(255) NOT NULL,
    email            VARCHAR(255) NOT NULL,
    signature_order  INT          NOT NULL,
    status           VARCHAR(50)  NOT NULL DEFAULT 'PENDING',
    signed_at        DATETIME,
    rejection_reason VARCHAR(500),
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_participants PRIMARY KEY (id),
    CONSTRAINT fk_participants_contract FOREIGN KEY (contract_id)
        REFERENCES contracts (id) ON DELETE CASCADE,
    CONSTRAINT uq_participant_order UNIQUE (contract_id, signature_order),
    CONSTRAINT chk_participants_status CHECK (status IN ('PENDING', 'NOTIFIED', 'SIGNED', 'REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- =============================================================================
-- Tabela de auditoria: cronologia imutável de todos os eventos do contrato.
-- Persistida com REQUIRES_NEW para sobreviver a rollbacks da transação principal.
-- =============================================================================
CREATE TABLE contract_events (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    contract_id BIGINT       NOT NULL,
    event_type  VARCHAR(100) NOT NULL,
    actor_email VARCHAR(255),                         -- quem provocou o evento
    description TEXT,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_contract_events PRIMARY KEY (id),
    CONSTRAINT fk_events_contract FOREIGN KEY (contract_id)
        REFERENCES contracts (id) ON DELETE CASCADE,
    CONSTRAINT chk_event_type CHECK (event_type IN (
        'CONTRACT_CREATED',
        'PARTICIPANT_NOTIFIED',
        'PARTICIPANT_SIGNED',
        'PARTICIPANT_REJECTED',
        'CONTRACT_COMPLETED',
        'CONTRACT_CANCELLED'
    ))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- Índices de suporte
CREATE INDEX idx_contracts_status       ON contracts (status);
CREATE INDEX idx_contracts_proposal     ON contracts (proposal_id);
CREATE INDEX idx_participants_contract  ON participants (contract_id);
CREATE INDEX idx_participants_order     ON participants (contract_id, signature_order);
CREATE INDEX idx_events_contract        ON contract_events (contract_id);
CREATE INDEX idx_events_created_at      ON contract_events (created_at);
