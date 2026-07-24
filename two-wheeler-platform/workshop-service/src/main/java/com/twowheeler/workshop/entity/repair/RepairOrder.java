package com.twowheeler.workshop.entity.repair;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "repair_orders", schema = "repair")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RepairOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "garage_id", nullable = false)
    private UUID garageId;

    @Column(name = "bay_id")
    private UUID bayId;

    @Column(name = "mechanic_id")
    private UUID mechanicId;

    // Nullable — links back to tow request if vehicle was towed in
    @Column(name = "towing_request_id")
    private UUID towingRequestId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RepairStatus status = RepairStatus.received;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "estimated_cost", precision = 12, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "final_cost", precision = 12, scale = 2)
    private BigDecimal finalCost;

    @Column(name = "estimated_completion")
    private LocalDate estimatedCompletion;

    @OneToMany(mappedBy = "repairOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<RepairStatusHistory> statusHistory = new ArrayList<>();

    @OneToMany(mappedBy = "repairOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<RepairPartsUsed> partsUsed = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum RepairStatus {
        received, diagnosed, in_progress, waiting_parts, ready, delivered, cancelled
    }
}
