-- ─────────────────────────────────────────────────────────────────────────────
-- V1__create_towing_schema.sql
-- Towing service — RDS Instance 3 (towing schema only — tracking schema
-- belongs to the location-tracking-service, built separately in Step 6)
-- ─────────────────────────────────────────────────────────────────────────────

CREATE SCHEMA IF NOT EXISTS towing;

CREATE TABLE towing.tow_requests (
    id                   UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id          UUID         NOT NULL,
    vehicle_id           UUID,
    pickup_lat           NUMERIC(10,6) NOT NULL,
    pickup_lng           NUMERIC(10,6) NOT NULL,
    pickup_address        VARCHAR(500) NOT NULL,
    destination_garage_id UUID         NOT NULL,
    status               VARCHAR(50)  NOT NULL DEFAULT 'pending'
                             CHECK (status IN ('pending','driver_assigned','picked_up',
                                               'dropped_off','completed','cancelled')),
    description          TEXT,
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE towing.tow_driver_vehicles (
    id                   UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    driver_id            UUID         NOT NULL,
    registration_number  VARCHAR(20)  NOT NULL,
    vehicle_type         VARCHAR(50)  NOT NULL,
    capacity             VARCHAR(50),
    status               VARCHAR(50)  NOT NULL DEFAULT 'active'
                             CHECK (status IN ('active','inactive','maintenance')),
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE towing.tow_driver_assignments (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    tow_request_id  UUID        NOT NULL REFERENCES towing.tow_requests(id),
    driver_id       UUID        NOT NULL,
    tow_vehicle_id  UUID        REFERENCES towing.tow_driver_vehicles(id),
    status          VARCHAR(50) NOT NULL DEFAULT 'assigned'
                        CHECK (status IN ('assigned','accepted','rejected',
                                          'picked_up','dropped_off','cancelled')),
    assigned_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    accepted_at     TIMESTAMPTZ,
    picked_up_at    TIMESTAMPTZ,
    dropped_off_at  TIMESTAMPTZ
);

-- Outbox for towing-events (tow.requested, tow.driver_assigned, tow.cancelled)
-- and tow.dropped_off (isolated topic)
CREATE TABLE towing.towing_outbox (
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
-- INDEXES
-- ═════════════════════════════════════════════════════════════════════════════

CREATE INDEX idx_tow_requests_customer    ON towing.tow_requests(customer_id);
CREATE INDEX idx_tow_requests_status      ON towing.tow_requests(status);
CREATE INDEX idx_tow_requests_garage      ON towing.tow_requests(destination_garage_id);
CREATE INDEX idx_tow_assignments_request  ON towing.tow_driver_assignments(tow_request_id);
CREATE INDEX idx_tow_assignments_driver   ON towing.tow_driver_assignments(driver_id);
CREATE INDEX idx_tow_assignments_status   ON towing.tow_driver_assignments(status);
CREATE INDEX idx_tow_vehicles_driver      ON towing.tow_driver_vehicles(driver_id);
CREATE INDEX idx_towing_outbox_status     ON towing.towing_outbox(status, created_at);
