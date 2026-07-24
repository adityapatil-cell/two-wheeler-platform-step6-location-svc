package com.twowheeler.location.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record GpsPositionRequest(
    @NotNull(message = "Latitude is required") BigDecimal latitude,
    @NotNull(message = "Longitude is required") BigDecimal longitude,
    BigDecimal speedKmh,
    Integer headingDegrees,
    BigDecimal accuracy
) {}
