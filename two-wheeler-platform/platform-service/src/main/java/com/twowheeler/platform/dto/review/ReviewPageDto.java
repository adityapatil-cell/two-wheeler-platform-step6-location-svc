package com.twowheeler.platform.dto.review;

import com.twowheeler.platform.entity.review.Review;
import org.springframework.data.domain.Page;
import java.util.List;

public record ReviewPageDto(
    List<ReviewDto> content,
    long totalElements,
    int totalPages,
    int currentPage,
    double averageRating
) {
    public static ReviewPageDto from(Page<Review> page, double avgRating) {
        return new ReviewPageDto(
            page.getContent().stream().map(ReviewDto::from).toList(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.getNumber(),
            Math.round(avgRating * 10.0) / 10.0
        );
    }
}
