package com.twowheeler.towing.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CancelTowRequest {

    @NotBlank(message = "Reason is required")
    private String reason;
}
