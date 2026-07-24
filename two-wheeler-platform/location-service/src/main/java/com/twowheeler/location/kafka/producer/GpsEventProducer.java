package com.twowheeler.location.kafka.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.twowheeler.location.dto.GpsPositionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.reactive.ReactiveKafkaProducerTemplate;
import org.springframework.stereotype.Component;
import org.apache.kafka.clients.producer.ProducerRecord;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Publishes live.gps_position to Kafka using Reactor Kafka — NOT the
 * standard Spring Kafka template (Phase 1 decision: Reactor Kafka only
 * in the location service, since it's the one service using WebFlux).
 *
 * Note: this is a direct publish, NOT outbox pattern. live.gps_position
 * is high-frequency, ephemeral data — losing the rare in-flight message during
 * a Kafka blip is acceptable (unlike repair/payment events, which use outbox
 * for guaranteed delivery). Redis remains the source of truth for live position;
 * this Kafka publish is just for the Towing service's trip audit consumer.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GpsEventProducer {

    private final ReactiveKafkaProducerTemplate<String, String> kafkaProducerTemplate;
    private final ObjectMapper objectMapper;

    public Mono<Void> publishPosition(GpsPositionDto position) {
        try {
            Map<String, Object> envelope = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "eventType", "live.gps_position",
                "version", "1.0",
                "timestamp", Instant.now().toString(),
                "data", Map.of(
                    "driverId", position.driverId().toString(),
                    "towRequestId", position.towRequestId().toString(),
                    "latitude", position.latitude(),
                    "longitude", position.longitude(),
                    "speedKmh", position.speedKmh(),
                    "headingDegrees", position.headingDegrees(),
                    "recordedAt", position.recordedAt().toString()
                )
            );
            String json = objectMapper.writeValueAsString(envelope);
            ProducerRecord<String, String> record = new ProducerRecord<>(
                "live.gps_position", position.driverId().toString(), json);

            return kafkaProducerTemplate.send(record)
                .doOnError(e -> log.warn("Failed to publish live.gps_position (non-critical): {}",
                    e.getMessage()))
                .onErrorResume(e -> Mono.empty()) // Don't fail the request if Kafka publish fails
                .then();

        } catch (Exception e) {
            log.warn("Failed to serialize GPS position event", e);
            return Mono.empty();
        }
    }
}
