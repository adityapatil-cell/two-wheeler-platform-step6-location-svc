-- ─────────────────────────────────────────────────────────────────────────────
-- V1__create_tracking_schema.sql
-- Location tracking service — RDS Instance 3 (tracking schema)
--
-- IMPORTANT: live GPS position during an active trip is NEVER stored here.
-- Live position lives in Redis only (key: driver:{driverId}:position, TTL 30s).
-- This schema stores only COMPLETED trip history, written once a trip ends.
-- ─────────────────────────────────────────────────────────────────────────────

CREATE SCHEMA IF NOT EXISTS tracking;

CREATE TABLE tracking.trip_history (
    id                 UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    tow_request_id     UUID          NOT NULL,
    driver_id          UUID          NOT NULL,
    start_lat          NUMERIC(10,6) NOT NULL,
    start_lng          NUMERIC(10,6) NOT NULL,
    end_lat            NUMERIC(10,6),
    end_lng            NUMERIC(10,6),
    total_distance_km  NUMERIC(8,2),
    duration_minutes   INT,
    started_at         TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    completed_at       TIMESTAMPTZ
);

CREATE TABLE tracking.gps_waypoints (
    id               UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    trip_history_id  UUID          NOT NULL REFERENCES tracking.trip_history(id),
    latitude         NUMERIC(10,6) NOT NULL,
    longitude        NUMERIC(10,6) NOT NULL,
    speed_kmh        NUMERIC(6,2),
    heading_degrees  INT,
    recorded_at      TIMESTAMPTZ   NOT NULL
);

CREATE INDEX idx_trip_history_tow_request ON tracking.trip_history(tow_request_id);
CREATE INDEX idx_trip_history_driver      ON tracking.trip_history(driver_id);
CREATE INDEX idx_gps_waypoints_trip       ON tracking.gps_waypoints(trip_history_id);
CREATE INDEX idx_gps_waypoints_recorded   ON tracking.gps_waypoints(recorded_at);
