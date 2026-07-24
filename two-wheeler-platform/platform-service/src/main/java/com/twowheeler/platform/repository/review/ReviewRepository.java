package com.twowheeler.platform.repository.review;

import com.twowheeler.platform.entity.review.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    Page<Review> findByTargetIdAndTargetType(UUID targetId,
        Review.TargetType targetType, Pageable pageable);

    boolean existsByReviewerIdAndReferenceIdAndReferenceType(UUID reviewerId,
        UUID referenceId, Review.ReferenceType referenceType);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.targetId = :targetId AND r.targetType = :targetType AND r.status = 'published'")
    Double findAverageRatingByTarget(UUID targetId, Review.TargetType targetType);
}
