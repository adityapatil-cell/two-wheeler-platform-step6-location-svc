package com.twowheeler.towing.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class MarkDropoffRequest {

    @NotNull(message = "Current latitude is required")
    private BigDecimal currentLat;

    @NotNull(message = "Current longitude is required")
    private BigDecimal currentLng;
}
