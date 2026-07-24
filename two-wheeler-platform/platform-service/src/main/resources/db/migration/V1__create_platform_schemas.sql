-- ─────────────────────────────────────────────────────────────────────────────
-- V1__create_platform_schemas.sql
-- Platform service — RDS Instance 4
-- Creates schemas: user, billing, notification, review
-- Matches ERD designed in Phase 1 Step 2
-- ─────────────────────────────────────────────────────────────────────────────

-- ─── Create schemas ───────────────────────────────────────────────────────────
CREATE SCHEMA IF NOT EXISTS "user";
CREATE SCHEMA IF NOT EXISTS billing;
CREATE SCHEMA IF NOT EXISTS notification;
CREATE SCHEMA IF NOT EXISTS review;

-- ═════════════════════════════════════════════════════════════════════════════
-- USER SCHEMA
-- ═════════════════════════════════════════════════════════════════════════════

CREATE TABLE "user".user_profiles (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cognito_sub        VARCHAR(255) NOT NULL UNIQUE,
    phone_number       VARCHAR(20)  NOT NULL UNIQUE,
    email              VARCHAR(255),
    full_name          VARCHAR(255) NOT NULL,
    role               VARCHAR(50)  NOT NULL
                           CHECK (role IN ('customer','garage_staff','tow_driver','platform_admin')),
    status             VARCHAR(50)  NOT NULL DEFAULT 'active'
                           CHECK (status IN ('active','inactive','suspended')),
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE "user".customer_profiles (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID NOT NULL UNIQUE REFERENCES "user".user_profiles(id),
    preferred_garage_id UUID,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE "user".garage_staff_profiles (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID        NOT NULL UNIQUE REFERENCES "user".user_profiles(id),
    garage_id  UUID        NOT NULL,
    staff_role VARCHAR(50) NOT NULL
                   CHECK (staff_role IN ('mechanic','owner','manager')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE "user".tow_driver_profiles (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id             UUID        NOT NULL UNIQUE REFERENCES "user".user_profiles(id),
    license_number      VARCHAR(50) NOT NULL,
    experience_years    INT         NOT NULL DEFAULT 0,
    availability_status VARCHAR(50) NOT NULL DEFAULT 'offline'
                            CHECK (availability_status IN ('online','offline','on_job')),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ═════════════════════════════════════════════════════════════════════════════
-- BILLING SCHEMA
-- ═════════════════════════════════════════════════════════════════════════════

CREATE TABLE billing.invoices (
    id             UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id    UUID           NOT NULL,
    reference_id   UUID           NOT NULL,
    reference_type VARCHAR(50)    NOT NULL
                       CHECK (reference_type IN ('repair_order','tow_request','marketplace')),
    amount         NUMERIC(12,2)  NOT NULL,
    tax            NUMERIC(12,2)  NOT NULL DEFAULT 0,
    total          NUMERIC(12,2)  NOT NULL,
    status         VARCHAR(50)    NOT NULL DEFAULT 'pending'
                       CHECK (status IN ('pending','paid','cancelled','refunded')),
    created_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE billing.invoice_items (
    id          UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_id  UUID          NOT NULL REFERENCES billing.invoices(id),
    description VARCHAR(500)  NOT NULL,
    quantity    INT           NOT NULL DEFAULT 1,
    unit_price  NUMERIC(12,2) NOT NULL,
    total       NUMERIC(12,2) NOT NULL,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE TABLE billing.payments (
    id                    UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    invoice_id            UUID          NOT NULL REFERENCES billing.invoices(id),
    payment_gateway_ref   VARCHAR(255),
    amount                NUMERIC(12,2) NOT NULL,
    method                VARCHAR(50)   NOT NULL
                              CHECK (method IN ('upi','card','netbanking','cash','wallet')),
    status                VARCHAR(50)   NOT NULL DEFAULT 'initiated'
                              CHECK (status IN ('initiated','completed','failed','refunded')),
    paid_at               TIMESTAMPTZ,
    created_at            TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

-- Outbox table for billing events
CREATE TABLE billing.billing_outbox (
    id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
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
-- NOTIFICATION SCHEMA
-- ═════════════════════════════════════════════════════════════════════════════

CREATE TABLE notification.notification_preferences (
    id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id       UUID        NOT NULL UNIQUE,
    sms_enabled   BOOLEAN     NOT NULL DEFAULT TRUE,
    email_enabled BOOLEAN     NOT NULL DEFAULT FALSE,
    push_enabled  BOOLEAN     NOT NULL DEFAULT TRUE,
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE notification.notification_log (
    id             UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID        NOT NULL,
    type           VARCHAR(100) NOT NULL,
    channel        VARCHAR(50)  NOT NULL
                       CHECK (channel IN ('sms','email','push')),
    reference_id   UUID,
    reference_type VARCHAR(100),
    message        TEXT         NOT NULL,
    status         VARCHAR(50)  NOT NULL DEFAULT 'pending'
                       CHECK (status IN ('pending','sent','failed')),
    sent_at        TIMESTAMPTZ,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- ═════════════════════════════════════════════════════════════════════════════
-- REVIEW SCHEMA
-- ═════════════════════════════════════════════════════════════════════════════

CREATE TABLE review.reviews (
    id             UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    reviewer_id    UUID        NOT NULL,
    target_id      UUID        NOT NULL,
    target_type    VARCHAR(50) NOT NULL
                       CHECK (target_type IN ('garage','mechanic','tow_driver')),
    rating         INT         NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment        TEXT,
    reference_id   UUID        NOT NULL,
    reference_type VARCHAR(50) NOT NULL
                       CHECK (reference_type IN ('repair_order','tow_request')),
    status         VARCHAR(50) NOT NULL DEFAULT 'published'
                       CHECK (status IN ('published','hidden','flagged')),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE review.review_responses (
    id           UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    review_id    UUID        NOT NULL UNIQUE REFERENCES review.reviews(id),
    responder_id UUID        NOT NULL,
    response     TEXT        NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ═════════════════════════════════════════════════════════════════════════════
-- INDEXES
-- ═════════════════════════════════════════════════════════════════════════════

CREATE INDEX idx_user_profiles_cognito_sub  ON "user".user_profiles(cognito_sub);
CREATE INDEX idx_user_profiles_phone        ON "user".user_profiles(phone_number);
CREATE INDEX idx_user_profiles_role         ON "user".user_profiles(role);
CREATE INDEX idx_invoices_customer          ON billing.invoices(customer_id);
CREATE INDEX idx_invoices_reference         ON billing.invoices(reference_id, reference_type);
CREATE INDEX idx_invoices_status            ON billing.invoices(status);
CREATE INDEX idx_payments_invoice           ON billing.payments(invoice_id);
CREATE INDEX idx_billing_outbox_status      ON billing.billing_outbox(status, created_at);
CREATE INDEX idx_notif_log_user             ON notification.notification_log(user_id);
CREATE INDEX idx_notif_log_status           ON notification.notification_log(status);
CREATE INDEX idx_reviews_target             ON review.reviews(target_id, target_type);
CREATE INDEX idx_reviews_reviewer           ON review.reviews(reviewer_id);
CREATE INDEX idx_reviews_reference          ON review.reviews(reference_id, reference_type);
