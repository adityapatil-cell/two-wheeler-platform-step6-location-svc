package com.twowheeler.towing.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twowheeler.towing.entity.TowRequest;
import com.twowheeler.towing.outbox.TowingOutboxEvent;
import com.twowheeler.towing.repository.TowingOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Publishes towing events via the Outbox pattern.
 *
 * Topic strategy from Phase 1:
 *   towing-events    (grouped) → tow.requested, tow.driver_assigned, tow.cancelled
 *   tow.dropped_off  (isolated) → high-priority, targeted at Workshop + Notification
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TowingEventProducer {

    private final TowingOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.MANDATORY)
    public void publishTowRequested(TowRequest tow) {
        Map<String, Object> data = new HashMap<>();
        data.put("towRequestId", tow.getId().toString());
        data.put("customerId", tow.getCustomerId().toString());
        data.put("vehicleId", tow.getVehicleId() != null ? tow.getVehicleId().toString() : null);
        data.put("pickupLat", tow.getPickupLat());
        data.put("pickupLng", tow.getPickupLng());
        data.put("pickupAddress", tow.getPickupAddress());
        data.put("destinationGarageId", tow.getDestinationGarageId().toString());
        data.put("requestedAt", tow.getCreatedAt().toString());

        save("towing-events", "tow.requested", tow.getId().toString(), data);
        log.info("Published tow.requested towRequestId={}", tow.getId());
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void publishDriverAssigned(TowRequest tow, UUID driverId,
                                      String driverName, String driverPhone,
                                      int estimatedArrivalMins) {
        Map<String, Object> data = new HashMap<>();
        data.put("towRequestId", tow.getId().toString());
        data.put("customerId", tow.getCustomerId().toString());
        data.put("driverId", driverId.toString());
        data.put("driverName", driverName);
        data.put("driverPhone", driverPhone);
        data.put("estimatedArrivalMins", estimatedArrivalMins);
        data.put("assignedAt", Instant.now().toString());

        save("towing-events", "tow.driver_assigned", tow.getId().toString(), data);
        log.info("Published tow.driver_assigned towRequestId={} driverId={}",
            tow.getId(), driverId);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void publishCancelled(TowRequest tow, String cancelledBy, String reason) {
        Map<String, Object> data = new HashMap<>();
        data.put("towRequestId", tow.getId().toString());
        data.put("customerId", tow.getCustomerId().toString());
        data.put("cancelledBy", cancelledBy);
        data.put("reason", reason);
        data.put("cancelledAt", Instant.now().toString());

        save("towing-events", "tow.cancelled", tow.getId().toString(), data);
        log.info("Published tow.cancelled towRequestId={}", tow.getId());
    }

    /**
     * Isolated high-priority topic — Workshop service uses this to enable
     * staff to manually link the pending drop-off to a new repair order.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void publishDroppedOff(TowRequest tow, UUID driverId) {
        Map<String, Object> data = new HashMap<>();
        data.put("towRequestId", tow.getId().toString());
        data.put("vehicleId", tow.getVehicleId() != null ? tow.getVehicleId().toString() : null);
        data.put("customerId", tow.getCustomerId().toString());
        data.put("driverId", driverId.toString());
        data.put("destinationGarageId", tow.getDestinationGarageId().toString());
        data.put("droppedOffAt", Instant.now().toString());
        data.put("pickupLocation", Map.of(
            "lat", tow.getPickupLat(),
            "lng", tow.getPickupLng(),
            "address", tow.getPickupAddress()
        ));

        save("tow.dropped_off", "tow.dropped_off", tow.getId().toString(), data);
        log.info("Published tow.dropped_off towRequestId={} garageId={}",
            tow.getId(), tow.getDestinationGarageId());
    }

    private void save(String topic, String eventType, String aggregateId, Map<String, Object> data) {
        try {
            Map<String, Object> envelope = Map.of(
                "eventId", UUID.randomUUID().toString(),
                "eventType", eventType,
                "version", "1.0",
                "timestamp", Instant.now().toString(),
                "data", data
            );
            TowingOutboxEvent event = TowingOutboxEvent.builder()
                .topic(topic)
                .eventType(eventType)
                .aggregateId(aggregateId)
                .payload(objectMapper.writeValueAsString(envelope))
                .build();
            outboxRepository.save(event);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize towing event: " + eventType, e);
        }
    }
}
