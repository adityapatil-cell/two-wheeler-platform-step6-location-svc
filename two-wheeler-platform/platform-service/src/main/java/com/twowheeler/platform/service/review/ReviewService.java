package com.twowheeler.platform.service.review;

import com.twowheeler.common.exception.ApiException;
import com.twowheeler.platform.dto.review.*;
import com.twowheeler.platform.entity.review.Review;
import com.twowheeler.platform.repository.review.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;

    @Transactional
    public ReviewDto submitReview(UUID reviewerId, SubmitReviewRequest request) {
        // One review per completed job
        boolean alreadyReviewed = reviewRepository
            .existsByReviewerIdAndReferenceIdAndReferenceType(
                reviewerId,
                request.getReferenceId(),
                Review.ReferenceType.valueOf(request.getReferenceType()));

        if (alreadyReviewed) {
            throw ApiException.conflict("REVIEW_ALREADY_SUBMITTED",
                "You have already reviewed this " + request.getReferenceType());
        }

        Review review = Review.builder()
            .reviewerId(reviewerId)
            .targetId(request.getTargetId())
            .targetType(Review.TargetType.valueOf(request.getTargetType()))
            .rating(request.getRating())
            .comment(request.getComment())
            .referenceId(request.getReferenceId())
            .referenceType(Review.ReferenceType.valueOf(request.getReferenceType()))
            .build();

        Review saved = reviewRepository.save(review);
        log.info("Review submitted: reviewId={} target={} rating={}",
            saved.getId(), saved.getTargetType(), saved.getRating());
        return ReviewDto.from(saved);
    }

    @Transactional(readOnly = true)
    public ReviewPageDto getReviewsByTarget(UUID targetId, String targetType, Pageable pageable) {
        Page<Review> page = reviewRepository.findByTargetIdAndTargetType(
            targetId, Review.TargetType.valueOf(targetType), pageable);
        Double avgRating = reviewRepository.findAverageRatingByTarget(
            targetId, Review.TargetType.valueOf(targetType));
        return ReviewPageDto.from(page, avgRating != null ? avgRating : 0.0);
    }
}
