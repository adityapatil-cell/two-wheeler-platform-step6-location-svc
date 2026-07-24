package com.twowheeler.location.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LivePositionResponseDto(
    UUID driverId,
    BigDecimal latitude,
    BigDecimal longitude,
    BigDecimal speedKmh,
    Instant updatedAt,
    boolean isStale
) {
    public static LivePositionResponseDto from(GpsPositionDto p) {
        boolean stale = p.recordedAt().isBefore(Instant.now().minusSeconds(30));
        return new LivePositionResponseDto(
            p.driverId(), p.latitude(), p.longitude(),
            p.speedKmh(), p.recordedAt(), stale
        );
    }
}
