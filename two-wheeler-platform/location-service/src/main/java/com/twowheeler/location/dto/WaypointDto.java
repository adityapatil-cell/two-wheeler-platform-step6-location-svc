package com.twowheeler.location.dto;

import com.twowheeler.location.entity.GpsWaypoint;
import java.math.BigDecimal;
import java.time.Instant;

public record WaypointDto(
    BigDecimal latitude,
    BigDecimal longitude,
    Instant recordedAt
) {
    public static WaypointDto from(GpsWaypoint w) {
        return new WaypointDto(w.getLatitude(), w.getLongitude(), w.getRecordedAt());
    }
}
