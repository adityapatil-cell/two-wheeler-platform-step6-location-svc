package com.twowheeler.towing.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tow_requests", schema = "towing")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TowRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "vehicle_id")
    private UUID vehicleId;

    @Column(name = "pickup_lat", nullable = false, precision = 10, scale = 6)
    private BigDecimal pickupLat;

    @Column(name = "pickup_lng", nullable = false, precision = 10, scale = 6)
    private BigDecimal pickupLng;

    @Column(name = "pickup_address", nullable = false)
    private String pickupAddress;

    @Column(name = "destination_garage_id", nullable = false)
    private UUID destinationGarageId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TowStatus status = TowStatus.pending;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "towRequest", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<TowDriverAssignment> assignments = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum TowStatus {
        pending, driver_assigned, picked_up, dropped_off, completed, cancelled
    }
}
