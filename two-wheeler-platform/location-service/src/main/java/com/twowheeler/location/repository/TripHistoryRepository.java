package com.twowheeler.location.repository;

import com.twowheeler.location.entity.TripHistory;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Reactive repository — returns Mono/Flux instead of blocking results.
 * Spring Data R2DBC generates the implementation from method names,
 * same convention as Spring Data JPA but fully non-blocking.
 */
@Repository
public interface TripHistoryRepository extends ReactiveCrudRepository<TripHistory, UUID> {
    Mono<TripHistory> findByTowRequestId(UUID towRequestId);
}
