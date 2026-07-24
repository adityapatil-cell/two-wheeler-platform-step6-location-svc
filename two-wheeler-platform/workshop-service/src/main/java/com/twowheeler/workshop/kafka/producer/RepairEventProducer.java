package com.twowheeler.workshop.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twowheeler.workshop.entity.repair.RepairOrder;
import com.twowheeler.workshop.outbox.RepairOutboxEvent;
import com.twowheeler.workshop.repository.repair.RepairOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Publishes repair events to Kafka via the Outbox pattern.
 *
 * Called inside @Transactional service methods — the outbox row
 * is written in the same DB transaction as the business change.
 * Debezium CDC reads the outbox table and publishes to Kafka.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RepairEventProducer {

    private final RepairOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.MANDATORY)
    public void publishStatusChanged(RepairOrder order,
                                     String previousStatus,
                                     String newStatus) {
        try {
            Map<String, Object> payload = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "eventType", "repair.status_changed",
                "version", "1.0",
                "timestamp", Instant.now().toString(),
                "data", Map.of(
                    "repairOrderId", order.getId().toString(),
                    "vehicleId", order.getVehicle().getId().toString(),
                    "customerId", order.getCustomerId().toString(),
                    "garageId", order.getGarageId().toString(),
                    "mechanicId", order.getMechanicId() != null
                        ? order.getMechanicId().toString() : null,
                    "towingRequestId", order.getTowingRequestId() != null
                        ? order.getTowingRequestId().toString() : null,
                    "previousStatus", previousStatus,
                    "currentStatus", newStatus,
                    "estimatedCompletion", order.getEstimatedCompletion() != null
                        ? order.getEstimatedCompletion().toString() : null
                )
            );

            RepairOutboxEvent event = RepairOutboxEvent.builder()
                .topic("repair.status_changed")
                .eventType("repair.status_changed")
                .aggregateId(order.getId().toString())
                .payload(objectMapper.writeValueAsString(payload))
                .build();

            outboxRepository.save(event);
            log.debug("Outbox event written: repair.status_changed repairOrderId={}",
                order.getId());

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize repair event", e);
        }
    }
}
