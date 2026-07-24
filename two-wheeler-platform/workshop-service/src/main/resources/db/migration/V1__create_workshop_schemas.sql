-- ─────────────────────────────────────────────────────────────────────────────
-- V1__create_workshop_schemas.sql
-- Workshop service — RDS Instance 1
-- Schemas: garage, repair, inventory
-- ─────────────────────────────────────────────────────────────────────────────

CREATE SCHEMA IF NOT EXISTS garage;
CREATE SCHEMA IF NOT EXISTS repair;
CREATE SCHEMA IF NOT EXISTS inventory;

-- ═════════════════════════════════════════════════════════════════════════════
-- GARAGE SCHEMA
-- ═════════════════════════════════════════════════════════════════════════════

CREATE TABLE garage.garages (
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    name       VARCHAR(255) NOT NULL,
    address    VARCHAR(500) NOT NULL,
    phone      VARCHAR(20)  NOT NULL,
    email      VARCHAR(255),
    status     VARCHAR(50)  NOT NULL DEFAULT 'active'
                   CHECK (status IN ('active','inactive','suspended')),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE garage.bays (
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    garage_id  UUID        NOT NULL REFERENCES garage.garages(id),
    bay_number INT         NOT NULL,
    status     VARCHAR(50) NOT NULL DEFAULT 'available'
                   CHECK (status IN ('available','occupied','maintenance')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (garage_id, bay_number)
);

CREATE TABLE garage.mechanics (
    id             UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    garage_id      UUID        NOT NULL REFERENCES garage.garages(id),
    user_id        UUID        NOT NULL,
    specialization VARCHAR(255),
    status         VARCHAR(50) NOT NULL DEFAULT 'active'
                       CHECK (status IN ('active','inactive','on_leave')),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ═════════════════════════════════════════════════════════════════════════════
-- REPAIR SCHEMA
-- ═════════════════════════════════════════════════════════════════════════════

CREATE TABLE repair.vehicles (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    registration_number VARCHAR(20) NOT NULL UNIQUE,
    make                VARCHAR(100) NOT NULL,
    model               VARCHAR(100) NOT NULL,
    year                INT          NOT NULL,
    owner_id            UUID         NOT NULL,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE repair.repair_orders (
    id                  UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    vehicle_id          UUID          NOT NULL REFERENCES repair.vehicles(id),
    customer_id         UUID          NOT NULL,
    garage_id           UUID          NOT NULL,
    bay_id              UUID,
    mechanic_id         UUID,
    towing_request_id   UUID,
    status              VARCHAR(50)   NOT NULL DEFAULT 'received'
                            CHECK (status IN ('received','diagnosed','in_progress',
                                              'waiting_parts','ready','delivered','cancelled')),
    description         TEXT,
    estimated_cost      NUMERIC(12,2),
    final_cost          NUMERIC(12,2),
    estimated_completion DATE,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE repair.repair_status_history (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    repair_order_id UUID        NOT NULL REFERENCES repair.repair_orders(id),
    status          VARCHAR(50) NOT NULL,
    notes           TEXT,
    changed_by      UUID        NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE repair.repair_parts_used (
    id              UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    repair_order_id UUID          NOT NULL REFERENCES repair.repair_orders(id),
    part_id         UUID          NOT NULL,
    quantity        INT           NOT NULL DEFAULT 1,
    unit_price      NUMERIC(12,2) NOT NULL,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Outbox for repair events (repair.status_changed, tow.dropped_off consumer)
CREATE TABLE repair.repair_outbox (
    id           UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    topic        VARCHAR(255) NOT NULL,
    event_type   VARCHAR(255) NOT NULL,
    aggregate_id VARCHAR(255) NOT NULL,
    payload      TEXT         NOT NULL,
    status       VARCHAR(50)  NOT NULL DEFAULT 'PENDING'
                     CHECK (status IN ('PENDING','PUBLISHED','FAILED')),
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    published_at TIMESTAMPTZ
);

-- ═════════════════════════════════════════════════════════════════════════════
-- INVENTORY SCHEMA
-- ═════════════════════════════════════════════════════════════════════════════

CREATE TABLE inventory.parts (
    id          UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(255)  NOT NULL,
    part_number VARCHAR(100)  NOT NULL UNIQUE,
    category    VARCHAR(100)  NOT NULL,
    description TEXT,
    unit_price  NUMERIC(12,2) NOT NULL,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE inventory.stock (
    id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    part_id       UUID        NOT NULL REFERENCES inventory.parts(id),
    garage_id     UUID        NOT NULL,
    quantity      INT         NOT NULL DEFAULT 0,
    min_threshold INT         NOT NULL DEFAULT 5,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (part_id, garage_id)
);

CREATE TABLE inventory.suppliers (
    id         UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    name       VARCHAR(255) NOT NULL,
    phone      VARCHAR(20),
    email      VARCHAR(255),
    address    TEXT,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE inventory.supplier_parts (
    id          UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    supplier_id UUID          NOT NULL REFERENCES inventory.suppliers(id),
    part_id     UUID          NOT NULL REFERENCES inventory.parts(id),
    cost_price  NUMERIC(12,2) NOT NULL,
    lead_days   INT           NOT NULL DEFAULT 1,
    UNIQUE (supplier_id, part_id)
);

-- ═════════════════════════════════════════════════════════════════════════════
-- INDEXES
-- ═════════════════════════════════════════════════════════════════════════════

CREATE INDEX idx_bays_garage         ON garage.bays(garage_id);
CREATE INDEX idx_mechanics_garage    ON garage.mechanics(garage_id);
CREATE INDEX idx_mechanics_user      ON garage.mechanics(user_id);
CREATE INDEX idx_vehicles_reg        ON repair.vehicles(registration_number);
CREATE INDEX idx_vehicles_owner      ON repair.vehicles(owner_id);
CREATE INDEX idx_repair_orders_garage    ON repair.repair_orders(garage_id);
CREATE INDEX idx_repair_orders_customer  ON repair.repair_orders(customer_id);
CREATE INDEX idx_repair_orders_status    ON repair.repair_orders(status);
CREATE INDEX idx_repair_orders_towing    ON repair.repair_orders(towing_request_id);
CREATE INDEX idx_repair_history_order    ON repair.repair_status_history(repair_order_id);
CREATE INDEX idx_repair_outbox_status    ON repair.repair_outbox(status, created_at);
CREATE INDEX idx_stock_garage        ON inventory.stock(garage_id);
CREATE INDEX idx_stock_part          ON inventory.stock(part_id);
