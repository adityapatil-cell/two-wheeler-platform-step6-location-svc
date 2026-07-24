package com.twowheeler.platform.entity.user;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "garage_staff_profiles", schema = "user")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GarageStaffProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private UserProfile userProfile;

    @Column(name = "garage_id", nullable = false)
    private UUID garageId;

    @Enumerated(EnumType.STRING)
    @Column(name = "staff_role", nullable = false)
    private StaffRole staffRole;

    @Column(name = "created_at", updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    public enum StaffRole {
        mechanic, owner, manager
    }
}
