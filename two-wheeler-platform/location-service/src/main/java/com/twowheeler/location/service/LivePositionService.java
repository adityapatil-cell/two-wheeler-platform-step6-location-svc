package com.twowheeler.location.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.twowheeler.location.dto.GpsPositionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Live GPS position store — Redis only, no Postgres.
 *
 * This is the CQRS "write model" for live position (Phase 1 decision):
 *   - Every GPS ping from a driver overwrites their position key
 *   - TTL of 30 seconds — if a driver goes silent (app closed, no signal),
 *     their position naturally expires and is considered stale
 *   - A second list key accumulates the trip's breadcrumb trail in Redis,
 *     which gets flushed to Postgres (gps_waypoints) only when the trip ends
 *
 * Key design:
 *   driver:{driverId}:position        → current position (JSON, TTL 30s)
 *   trip:{towRequestId}:waypoints     → list of all positions during this trip (no TTL, cleared on trip end)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LivePositionService {

    private final ReactiveStringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    private static final Duration POSITION_TTL = Duration.ofSeconds(30);
    private static final String POSITION_KEY_PREFIX  = "driver:";
    private static final String POSITION_KEY_SUFFIX  = ":position";
    private static final String WAYPOINTS_KEY_PREFIX = "trip:";
    private static final String WAYPOINTS_KEY_SUFFIX = ":waypoints";

    /**
     * Called on every GPS ping (from WebSocket or REST fallback).
     * Overwrites the driver's live position and appends to the trip's
     * in-memory waypoint list for later persistence.
     */
    public Mono<Void> updatePosition(UUID driverId, UUID towRequestId, GpsPositionDto position) {
        try {
            String json = objectMapper.writeValueAsString(position);
            String positionKey  = POSITION_KEY_PREFIX + driverId + POSITION_KEY_SUFFIX;
            String waypointsKey = WAYPOINTS_KEY_PREFIX + towRequestId + WAYPOINTS_KEY_SUFFIX;

            Mono<Boolean> setPosition = redisTemplate.opsForValue()
                .set(positionKey, json, POSITION_TTL);

            Mono<Long> appendWaypoint = redisTemplate.opsForList()
                .rightPush(waypointsKey, json);

            return Mono.when(setPosition, appendWaypoint)
                .doOnSuccess(v -> log.debug("Position updated: driverId={} lat={} lng={}",
                    driverId, position.latitude(), position.longitude()));

        } catch (Exception e) {
            log.error("Failed to update position for driverId={}", driverId, e);
            return Mono.error(e);
        }
    }

    /**
     * Fast read — used by the customer app to show live driver location.
     * Returns null if position has expired (driver offline > 30s).
     */
    public Mono<GpsPositionDto> getCurrentPosition(UUID driverId) {
        String positionKey = POSITION_KEY_PREFIX + driverId + POSITION_KEY_SUFFIX;
        return redisTemplate.opsForValue().get(positionKey)
            .map(json -> {
                try {
                    return objectMapper.readValue(json, GpsPositionDto.class);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to parse cached position", e);
                }
            });
    }

    /**
     * Called when a trip ends — retrieves the full breadcrumb trail
     * accumulated during the trip, for bulk insert into Postgres.
     */
    public Flux<GpsPositionDto> getTripWaypoints(UUID towRequestId) {
        String waypointsKey = WAYPOINTS_KEY_PREFIX + towRequestId + WAYPOINTS_KEY_SUFFIX;
        return redisTemplate.opsForList().range(waypointsKey, 0, -1)
            .map(json -> {
                try {
                    return objectMapper.readValue(json, GpsPositionDto.class);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to parse waypoint", e);
                }
            });
    }

    /** Clears the in-memory waypoint list after persisting to Postgres */
    public Mono<Boolean> clearTripWaypoints(UUID towRequestId) {
        String waypointsKey = WAYPOINTS_KEY_PREFIX + towRequestId + WAYPOINTS_KEY_SUFFIX;
        return redisTemplate.delete(waypointsKey).map(count -> count > 0);
    }
}
