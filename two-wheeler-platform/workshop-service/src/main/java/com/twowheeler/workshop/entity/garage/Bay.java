package com.twowheeler.workshop.entity.garage;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bays", schema = "garage")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bay {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "garage_id", nullable = false)
    private Garage garage;

    @Column(name = "bay_number", nullable = false)
    private Integer bayNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private BayStatus status = BayStatus.available;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    public enum BayStatus { available, occupied, maintenance }
}
