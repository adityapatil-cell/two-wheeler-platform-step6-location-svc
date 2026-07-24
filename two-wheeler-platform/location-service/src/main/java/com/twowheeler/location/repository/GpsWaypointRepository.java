package com.twowheeler.location.repository;

import com.twowheeler.location.entity.GpsWaypoint;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface GpsWaypointRepository extends ReactiveCrudRepository<GpsWaypoint, UUID> {
    Flux<GpsWaypoint> findByTripHistoryIdOrderByRecordedAtAsc(UUID tripHistoryId);
}