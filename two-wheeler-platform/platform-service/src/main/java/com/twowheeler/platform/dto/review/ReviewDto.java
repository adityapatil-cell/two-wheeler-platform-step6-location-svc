package com.twowheeler.platform.dto.review;

import com.twowheeler.platform.entity.review.Review;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReviewDto(
    UUID id,
    UUID reviewerId,
    UUID targetId,
    String targetType,
    Integer rating,
    String comment,
    UUID referenceId,
    String referenceType,
    String status,
    Instant createdAt
) {
    public static ReviewDto from(Review r) {
        return new ReviewDto(
            r.getId(), r.getReviewerId(), r.getTargetId(),
            r.getTargetType().name(), r.getRating(), r.getComment(),
            r.getReferenceId(), r.getReferenceType().name(),
            r.getStatus().name(), r.getCreatedAt()
        );
    }
}
