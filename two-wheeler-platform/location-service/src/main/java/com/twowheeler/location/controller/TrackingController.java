package com.twowheeler.location.controller;

import com.twowheeler.location.dto.*;
import com.twowheeler.location.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

/**
 * Reactive REST controller — Spring WebFlux. Methods return Mono<T>
 * instead of ResponseEntity<T> directly; Spring handles the reactive
 * subscription and response writing.
 */
@RestController
@RequestMapping("/api/v1/tracking")
@RequiredArgsConstructor
@Tag(name = "Tracking", description = "Live GPS tracking and trip history")
public class TrackingController {

    private final TrackingService trackingService;

    @GetMapping("/driver/{driverId}/position")
    @PreAuthorize("hasAnyRole('CUSTOMER','GARAGE_STAFF')")
    @Operation(summary = "Get live GPS position of a driver — reads from Redis CQRS model")
    public Mono<LivePositionResponseDto> getCurrentPosition(@PathVariable UUID driverId) {
        return trackingService.getCurrentPosition(driverId);
    }

    @PostMapping("/driver/{driverId}/position")
    @PreAuthorize("hasRole('TOW_DRIVER')")
    @Operation(summary = "REST fallback for GPS ping — primary channel is WebSocket")
    public Mono<PingAckDto> recordPosition(
            @PathVariable UUID driverId,
            @RequestParam UUID towRequestId,
            @Valid @RequestBody GpsPositionRequest request) {

        GpsPositionDto position = new GpsPositionDto(
            driverId, towRequestId,
            request.latitude(), request.longitude(),
            request.speedKmh(), request.headingDegrees(),
            request.accuracy(), Instant.now()
        );

        return trackingService.recordPositionFallback(driverId, towRequestId, position)
            .thenReturn(new PingAckDto(true, 5));
    }

    @GetMapping("/trip/{towRequestId}/history")
    @PreAuthorize("hasAnyRole('CUSTOMER','GARAGE_STAFF')")
    @Operation(summary = "Get completed trip GPS waypoints for route replay")
    public Mono<TripHistoryDto> getTripHistory(@PathVariable UUID towRequestId) {
        return trackingService.getTripHistory(towRequestId);
    }
}
