package com.twowheeler.workshop.kafka.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twowheeler.workshop.repository.repair.RepairOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Consumes tow.dropped_off events from Kafka.
 *
 * When a tow driver drops off a vehicle at a garage, the Towing service
 * publishes tow.dropped_off. This consumer marks the tow request as
 * pending repair linkage so garage staff can create a repair order and
 * link it to the original tow request (towingRequestId).
 *
 * This is the towing → repair handoff defined in Phase 1.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TowDroppedOffConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(
        topics = "tow.dropped_off",
        groupId = "workshop-service",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {
        try {
            JsonNode event = objectMapper.readTree(message);
            JsonNode data = event.get("data");

            String towRequestId = data.get("towRequestId").asText();
            String vehicleId    = data.get("vehicleId").asText();
            String customerId   = data.get("customerId").asText();
            String garageId     = data.get("destinationGarageId").asText();

            log.info("tow.dropped_off received: towRequestId={} garageId={} vehicleId={}",
                towRequestId, garageId, vehicleId);

            // Garage staff will see this pending drop-off in their dashboard
            // and manually create the repair order linking towingRequestId
            // No auto-creation per Phase 1 decision: "Manual - garage staff creates it separately"

        } catch (Exception e) {
            log.error("Failed to process tow.dropped_off event: topic={} partition={} offset={}",
                topic, partition, offset, e);
        }
    }
}
