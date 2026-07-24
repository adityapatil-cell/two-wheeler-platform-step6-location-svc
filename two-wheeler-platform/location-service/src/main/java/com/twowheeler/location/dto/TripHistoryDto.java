package com.twowheeler.location.dto;

import com.twowheeler.location.entity.TripHistory;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TripHistoryDto(
    UUID tripId,
    UUID towRequestId,
    BigDecimal totalDistanceKm,
    Integer durationMinutes,
    Instant startedAt,
    Instant completedAt,
    List<WaypointDto> waypoints
) {
    public static TripHistoryDto from(TripHistory t, List<WaypointDto> waypoints) {
        return new TripHistoryDto(
            t.getId(), t.getTowRequestId(), t.getTotalDistanceKm(),
            t.getDurationMinutes(), t.getStartedAt(), t.getCompletedAt(),
            waypoints
        );
    }
}
