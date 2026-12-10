-- ============================================================
-- V2: Domain tables for RFP Monster
--     Users, RFPs, Proposals, Proposal Items, Audit Log
-- ============================================================

-- ── Users (sales reps and managers) ──────────────────────────
CREATE TABLE users (
    id         uuid         NOT NULL PRIMARY KEY,
    name       varchar(100) NOT NULL,
    email      varchar(255) NOT NULL UNIQUE,
    role       varchar(20)  NOT NULL,
    created_at timestamptz  NOT NULL DEFAULT now()
);

-- ── RFPs (Requests for Proposal from customers) ───────────────
CREATE TABLE rfps (
    id            uuid         NOT NULL PRIMARY KEY,
    title         varchar(255) NOT NULL,
    description   text,
    customer_name varchar(255) NOT NULL,
    status        varchar(30)  NOT NULL DEFAULT 'OPEN',
    created_by    uuid         NOT NULL REFERENCES users (id),
    created_at    timestamptz  NOT NULL DEFAULT now(),
    updated_at    timestamptz  NOT NULL DEFAULT now()
);

-- ── Proposals (our bids in response to an RFP) ────────────────
--
-- Status lifecycle:
--   DRAFT → PENDING_APPROVAL (discount ≥ 20%) or SUBMITTED (discount < 20%)
--   PENDING_APPROVAL → SUBMITTED (approved) or REJECTED (rejected)
--   REJECTED → DRAFT (revised by sales rep)
CREATE TABLE proposals (
    id               uuid        NOT NULL PRIMARY KEY,
    rfp_id           uuid        NOT NULL REFERENCES rfps (id),
    created_by       uuid        NOT NULL REFERENCES users (id),
    status           varchar(30) NOT NULL DEFAULT 'DRAFT',
    rejection_reason text,
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now()
);

-- ── Proposal line items (each with its own discount) ──────────
--
-- discount_pct is a decimal fraction: 0.0000 = 0%, 0.2000 = 20%
-- Finance threshold: any value >= 0.2000 triggers approval workflow
CREATE TABLE proposal_items (
    id           uuid           NOT NULL PRIMARY KEY,
    proposal_id  uuid           NOT NULL REFERENCES proposals (id),
    description  varchar(500)   NOT NULL,
    unit_price   numeric(12, 2) NOT NULL,
    quantity     int            NOT NULL DEFAULT 1,
    discount_pct numeric(5, 4)  NOT NULL DEFAULT 0.0000
);

-- ── Audit log (immutable record of all high-stakes changes) ───
CREATE TABLE audit_log (
    id          uuid         NOT NULL PRIMARY KEY,
    entity_type varchar(50)  NOT NULL,
    entity_id   uuid         NOT NULL,
    action      varchar(50)  NOT NULL,
    actor_id    uuid,
    actor_name  varchar(100),
    occurred_at timestamptz  NOT NULL DEFAULT now(),
    changes     text
);

CREATE INDEX idx_audit_log_entity   ON audit_log (entity_type, entity_id);
CREATE INDEX idx_audit_log_occurred ON audit_log (occurred_at DESC);
CREATE INDEX idx_audit_log_actor    ON audit_log (actor_id);

-- ── Seed: two users for local dev ─────────────────────────────
INSERT INTO users (id, name, email, role)
VALUES ('11111111-0000-0000-0000-000000000001', 'Alice Sales',  'alice@example.com', 'SALES_REP'),
       ('22222222-0000-0000-0000-000000000002', 'Bob Manager',  'bob@example.com',   'MANAGER');
