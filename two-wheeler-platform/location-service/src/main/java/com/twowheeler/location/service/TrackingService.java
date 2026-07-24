package com.twowheeler.location.service;

import com.twowheeler.location.dto.*;
import com.twowheeler.location.entity.GpsWaypoint;
import com.twowheeler.location.entity.TripHistory;
import com.twowheeler.location.repository.GpsWaypointRepository;
import com.twowheeler.location.repository.TripHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingService {

    private final LivePositionService livePositionService;
    private final TripHistoryRepository tripHistoryRepository;
    private final GpsWaypointRepository gpsWaypointRepository;

    /** Fast read — customer/garage staff polling the live driver position */
    public Mono<LivePositionResponseDto> getCurrentPosition(UUID driverId) {
        return livePositionService.getCurrentPosition(driverId)
            .map(LivePositionResponseDto::from);
    }

    /** REST fallback — used when WebSocket connection is unavailable */
    public Mono<Void> recordPositionFallback(UUID driverId, UUID towRequestId, GpsPositionDto position) {
        return livePositionService.updatePosition(driverId, towRequestId, position);
    }

    /**
     * Called when a trip completes (driver marks dropoff).
     * Persists the Redis breadcrumb trail to Postgres as permanent trip history,
     * then clears the Redis trip waypoint list.
     */
    public Mono<TripHistory> completeTripAndPersist(UUID towRequestId, UUID driverId,
                                                     BigDecimal startLat, BigDecimal startLng,
                                                     BigDecimal endLat, BigDecimal endLng,
                                                     Instant startedAt) {
        return livePositionService.getTripWaypoints(towRequestId)
            .collectList()
            .flatMap(waypoints -> {
                BigDecimal totalDistance = calculateTotalDistance(waypoints);
                int durationMinutes = (int) Duration.between(startedAt, Instant.now()).toMinutes();

                TripHistory trip = TripHistory.builder()
                    .id(UUID.randomUUID())
                    .towRequestId(towRequestId)
                    .driverId(driverId)
                    .startLat(startLat)
                    .startLng(startLng)
                    .endLat(endLat)
                    .endLng(endLng)
                    .totalDistanceKm(totalDistance)
                    .durationMinutes(durationMinutes)
                    .startedAt(startedAt)
                    .completedAt(Instant.now())
                    .build();

                return tripHistoryRepository.save(trip)
                    .flatMap(savedTrip ->
                        persistWaypoints(savedTrip.getId(), waypoints)
                            .then(livePositionService.clearTripWaypoints(towRequestId))
                            .thenReturn(savedTrip)
                    );
            })
            .doOnSuccess(t -> log.info("Trip persisted: tripId={} towRequestId={} distance={}km",
                t.getId(), towRequestId, t.getTotalDistanceKm()));
    }

    /** Get full trip history with waypoints — for route replay */
    public Mono<TripHistoryDto> getTripHistory(UUID towRequestId) {
        return tripHistoryRepository.findByTowRequestId(towRequestId)
            .flatMap(trip ->
                gpsWaypointRepository.findByTripHistoryIdOrderByRecordedAtAsc(trip.getId())
                    .map(WaypointDto::from)
                    .collectList()
                    .map(waypoints -> TripHistoryDto.from(trip, waypoints))
            );
    }

    private Mono<Void> persistWaypoints(UUID tripHistoryId, List<GpsPositionDto> waypoints) {
        return Flux.fromIterable(waypoints)
            .map(w -> GpsWaypoint.builder()
                .id(UUID.randomUUID())
                .tripHistoryId(tripHistoryId)
                .latitude(w.latitude())
                .longitude(w.longitude())
                .speedKmh(w.speedKmh())
                .headingDegrees(w.headingDegrees())
                .recordedAt(w.recordedAt())
                .build())
            .flatMap(gpsWaypointRepository::save)
            .then();
    }

    private BigDecimal calculateTotalDistance(List<GpsPositionDto> waypoints) {
        if (waypoints.size() < 2) return BigDecimal.ZERO;
        double totalKm = 0;
        for (int i = 1; i < waypoints.size(); i++) {
            totalKm += haversineKm(
                waypoints.get(i - 1).latitude().doubleValue(),
                waypoints.get(i - 1).longitude().doubleValue(),
                waypoints.get(i).latitude().doubleValue(),
                waypoints.get(i).longitude().doubleValue()
            );
        }
        return BigDecimal.valueOf(totalKm).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double earthRadiusKm = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
            * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadiusKm * c;
    }
}
