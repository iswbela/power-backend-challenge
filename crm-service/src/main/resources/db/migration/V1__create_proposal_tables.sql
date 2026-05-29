-- =============================================================================
-- V1 – Estrutura inicial do CRM Service
-- Propostas comerciais e seus itens
-- =============================================================================

CREATE TABLE proposals (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    external_id   VARCHAR(36)     NOT NULL,           -- UUID público exposto na API
    title         VARCHAR(255)    NOT NULL,
    customer_name VARCHAR(255)    NOT NULL,
    customer_email VARCHAR(255)   NOT NULL,
    status        VARCHAR(50)     NOT NULL DEFAULT 'DRAFT',
    total_amount  DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    notes         TEXT,
    contract_id   VARCHAR(36),                        -- ID do contrato gerado no SIGN
    version       BIGINT          NOT NULL DEFAULT 0, -- Optimistic locking
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_proposals PRIMARY KEY (id),
    CONSTRAINT uq_proposals_external_id UNIQUE (external_id),
    CONSTRAINT chk_proposals_status CHECK (status IN (
        'DRAFT', 'PENDING_REVIEW', 'APPROVED', 'REJECTED',
        'CONTRACT_SENT', 'CONTRACT_SIGNED', 'CONTRACT_CANCELLED'
    ))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE proposal_items (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    proposal_id   BIGINT          NOT NULL,
    description   VARCHAR(500)    NOT NULL,
    quantity      INT             NOT NULL DEFAULT 1,
    unit_price    DECIMAL(15, 2)  NOT NULL,
    total_price   DECIMAL(15, 2)  NOT NULL,
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT pk_proposal_items PRIMARY KEY (id),
    CONSTRAINT fk_proposal_items_proposal FOREIGN KEY (proposal_id)
        REFERENCES proposals (id) ON DELETE CASCADE,
    CONSTRAINT chk_quantity CHECK (quantity > 0),
    CONSTRAINT chk_unit_price CHECK (unit_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- Índices de suporte a consultas frequentes
CREATE INDEX idx_proposals_status       ON proposals (status);
CREATE INDEX idx_proposals_customer     ON proposals (customer_email);
CREATE INDEX idx_proposals_created_at   ON proposals (created_at);
CREATE INDEX idx_proposal_items_proposal ON proposal_items (proposal_id);
