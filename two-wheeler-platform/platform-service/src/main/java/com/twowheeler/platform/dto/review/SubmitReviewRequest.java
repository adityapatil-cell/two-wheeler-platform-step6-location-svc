package com.twowheeler.platform.dto.review;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

@Data
public class SubmitReviewRequest {

    @NotNull(message = "Target ID is required")
    private UUID targetId;

    @NotBlank(message = "Target type is required")
    @Pattern(regexp = "^(garage|mechanic|tow_driver)$",
             message = "Target type must be: garage, mechanic or tow_driver")
    private String targetType;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    @Size(max = 1000, message = "Comment must not exceed 1000 characters")
    private String comment;

    @NotNull(message = "Reference ID is required")
    private UUID referenceId;

    @NotBlank(message = "Reference type is required")
    @Pattern(regexp = "^(repair_order|tow_request)$",
             message = "Reference type must be: repair_order or tow_request")
    private String referenceType;
}
