package com.twowheeler.location.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record GpsPositionDto(
    UUID driverId,
    UUID towRequestId,
    BigDecimal latitude,
    BigDecimal longitude,
    BigDecimal speedKmh,
    Integer headingDegrees,
    BigDecimal accuracy,
    Instant recordedAt
) {
    @JsonCreator
    public GpsPositionDto(
        @JsonProperty("driverId") UUID driverId,
        @JsonProperty("towRequestId") UUID towRequestId,
        @JsonProperty("latitude") BigDecimal latitude,
        @JsonProperty("longitude") BigDecimal longitude,
        @JsonProperty("speedKmh") BigDecimal speedKmh,
        @JsonProperty("headingDegrees") Integer headingDegrees,
        @JsonProperty("accuracy") BigDecimal accuracy,
        @JsonProperty("recordedAt") Instant recordedAt
    ) {
        this.driverId = driverId;
        this.towRequestId = towRequestId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.speedKmh = speedKmh;
        this.headingDegrees = headingDegrees;
        this.accuracy = accuracy;
        this.recordedAt = recordedAt != null ? recordedAt : Instant.now();
    }
}
