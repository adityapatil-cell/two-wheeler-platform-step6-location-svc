package com.twowheeler.platform.entity.review;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "review_responses", schema = "review")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReviewResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_id", nullable = false, unique = true)
    private Review review;

    @Column(name = "responder_id", nullable = false)
    private UUID responderId;

    @Column(name = "response", nullable = false)
    private String response;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
