package com.twowheeler.towing.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tow_driver_assignments", schema = "towing")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TowDriverAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tow_request_id", nullable = false)
    private TowRequest towRequest;

    @Column(name = "driver_id", nullable = false)
    private UUID driverId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tow_vehicle_id")
    private TowDriverVehicle towVehicle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AssignmentStatus status = AssignmentStatus.assigned;

    @Column(name = "assigned_at")
    @Builder.Default
    private Instant assignedAt = Instant.now();

    @Column(name = "accepted_at")
    private Instant acceptedAt;

    @Column(name = "picked_up_at")
    private Instant pickedUpAt;

    @Column(name = "dropped_off_at")
    private Instant droppedOffAt;

    public enum AssignmentStatus {
        assigned, accepted, rejected, picked_up, dropped_off, cancelled
    }
}
