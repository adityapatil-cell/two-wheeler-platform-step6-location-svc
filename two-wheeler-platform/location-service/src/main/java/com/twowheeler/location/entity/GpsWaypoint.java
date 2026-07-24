package com.twowheeler.location.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * R2DBC entity — breadcrumb trail for a completed trip.
 * Bulk-inserted from Redis position history when a trip ends —
 * NOT written on every live GPS ping (that goes to Redis only).
 */
@Table(schema = "tracking", value = "gps_waypoints")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GpsWaypoint {

    @Id
    private UUID id;

    @Column("trip_history_id")
    private UUID tripHistoryId;

    private BigDecimal latitude;
    private BigDecimal longitude;

    @Column("speed_kmh")
    private BigDecimal speedKmh;

    @Column("heading_degrees")
    private Integer headingDegrees;

    @Column("recorded_at")
    private Instant recordedAt;
}
