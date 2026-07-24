package com.twowheeler.platform.dto.user;

import com.twowheeler.platform.entity.user.UserProfile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

// ─── Response DTO ──────────────────────────────────────────────────────────────
@Getter @Builder
class UserProfileDtoBase {
    private UUID id;
    private String phoneNumber;
    private String email;
    private String fullName;
    private String role;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}

public record UserProfileDto(
    UUID id,
    String phoneNumber,
    String email,
    String fullName,
    String role,
    String status,
    Instant createdAt,
    Instant updatedAt
) {
    public static UserProfileDto from(UserProfile p) {
        return new UserProfileDto(
            p.getId(), p.getPhoneNumber(), p.getEmail(),
            p.getFullName(), p.getRole().name(), p.getStatus().name(),
            p.getCreatedAt(), p.getUpdatedAt()
        );
    }
}
