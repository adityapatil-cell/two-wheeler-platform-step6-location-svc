package com.twowheeler.location.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * R2DBC entity — NOT JPA. No annotations like @Entity/@OneToMany.
 * R2DBC is reactive: simple POJOs mapped via Spring Data R2DBC conventions.
 *
 * Written ONCE when a trip completes (not during the live trip).
 * Live position during the trip lives in Redis only.
 */
@Table(schema = "tracking", value = "trip_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TripHistory {

    @Id
    private UUID id;

    @Column("tow_request_id")
    private UUID towRequestId;

    @Column("driver_id")
    private UUID driverId;

    @Column("start_lat")
    private BigDecimal startLat;

    @Column("start_lng")
    private BigDecimal startLng;

    @Column("end_lat")
    private BigDecimal endLat;

    @Column("end_lng")
    private BigDecimal endLng;

    @Column("total_distance_km")
    private BigDecimal totalDistanceKm;

    @Column("duration_minutes")
    private Integer durationMinutes;

    @Column("started_at")
    private Instant startedAt;

    @Column("completed_at")
    private Instant completedAt;
}
