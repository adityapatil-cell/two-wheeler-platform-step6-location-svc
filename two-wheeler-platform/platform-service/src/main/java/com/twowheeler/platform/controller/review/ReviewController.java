package com.twowheeler.platform.controller.review;

import com.twowheeler.platform.dto.review.*;
import com.twowheeler.platform.service.review.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Garage, mechanic and driver reviews")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/target/{targetId}")
    @Operation(summary = "Get all reviews for a target — public")
    public ResponseEntity<ReviewPageDto> getReviews(
            @PathVariable UUID targetId,
            @RequestParam String targetType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
            reviewService.getReviewsByTarget(targetId, targetType, PageRequest.of(page, size)));
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Submit a review after a completed job")
    public ResponseEntity<ReviewDto> submitReview(
            @RequestHeader("X-User-Id") String reviewerId,
            @Valid @RequestBody SubmitReviewRequest request) {
        return ResponseEntity.ok(
            reviewService.submitReview(UUID.fromString(reviewerId), request));
    }
}
