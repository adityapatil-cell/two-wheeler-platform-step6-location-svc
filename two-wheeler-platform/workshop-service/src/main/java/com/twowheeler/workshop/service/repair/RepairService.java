package com.twowheeler.workshop.service.repair;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.twowheeler.common.exception.ApiException;
import com.twowheeler.workshop.dto.repair.*;
import com.twowheeler.workshop.entity.repair.*;
import com.twowheeler.workshop.kafka.producer.RepairEventProducer;
import com.twowheeler.workshop.repository.repair.RepairOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RepairService {

    private final RepairOrderRepository repairOrderRepository;
    private final RepairEventProducer repairEventProducer;
    private final ObjectMapper objectMapper;

    @Transactional
    public RepairOrderDto createRepairOrder(CreateRepairOrderRequest req, UUID mechanicId) {
        // Find or create vehicle
        Vehicle vehicle = Vehicle.builder()
            .registrationNumber(req.getRegistrationNumber())
            .make(req.getMake())
            .model(req.getModel())
            .year(req.getYear())
            .ownerId(req.getCustomerId())
            .build();

        RepairOrder order = RepairOrder.builder()
            .vehicle(vehicle)
            .customerId(req.getCustomerId())
            .garageId(req.getGarageId())
            .bayId(req.getBayId())
            .mechanicId(mechanicId)
            .towingRequestId(req.getTowingRequestId())
            .description(req.getDescription())
            .estimatedCost(req.getEstimatedCost())
            .status(RepairOrder.RepairStatus.received)
            .build();

        // Add initial status history entry
        RepairStatusHistory history = RepairStatusHistory.builder()
            .repairOrder(order)
            .status(RepairOrder.RepairStatus.received.name())
            .notes("Repair order created")
            .changedBy(mechanicId)
            .build();
        order.getStatusHistory().add(history);

        RepairOrder saved = repairOrderRepository.save(order);
        log.info("Repair order created: repairOrderId={} garageId={}", saved.getId(), saved.getGarageId());
        return RepairOrderDto.from(saved);
    }

    @Transactional
    public RepairOrderDto updateStatus(UUID repairOrderId, UpdateStatusRequest req, UUID changedBy) {
        RepairOrder order = repairOrderRepository.findById(repairOrderId)
            .orElseThrow(() -> ApiException.notFound("RepairOrder", repairOrderId.toString()));

        RepairOrder.RepairStatus previousStatus = order.getStatus();
        RepairOrder.RepairStatus newStatus = RepairOrder.RepairStatus.valueOf(req.getStatus());
        order.setStatus(newStatus);

        if (req.getEstimatedCompletionDate() != null) {
            order.setEstimatedCompletion(req.getEstimatedCompletionDate());
        }

        // Append status history — CQRS write model update
        RepairStatusHistory history = RepairStatusHistory.builder()
            .repairOrder(order)
            .status(newStatus.name())
            .notes(req.getNotes())
            .changedBy(changedBy)
            .build();
        order.getStatusHistory().add(history);

        RepairOrder saved = repairOrderRepository.save(order);

        // Publish repair.status_changed to Kafka via outbox (same transaction)
        repairEventProducer.publishStatusChanged(saved, previousStatus.name(), newStatus.name());

        log.info("Repair status updated: repairOrderId={} {} → {}",
            saved.getId(), previousStatus, newStatus);
        return RepairOrderDto.from(saved);
    }

    @Transactional(readOnly = true)
    public RepairOrderDto getRepairOrder(UUID repairOrderId) {
        return repairOrderRepository.findByIdWithDetails(repairOrderId)
            .map(RepairOrderDto::from)
            .orElseThrow(() -> ApiException.notFound("RepairOrder", repairOrderId.toString()));
    }

    @Transactional(readOnly = true)
    public RepairTrackDto trackRepairOrder(UUID repairOrderId) {
        RepairOrder order = repairOrderRepository.findByIdWithDetails(repairOrderId)
            .orElseThrow(() -> ApiException.notFound("RepairOrder", repairOrderId.toString()));
        return RepairTrackDto.from(order);
    }

    @Transactional(readOnly = true)
    public Page<RepairOrderSummaryDto> listRepairOrders(UUID garageId,
            UUID customerId, String status, Pageable pageable) {
        if (garageId != null && status != null) {
            return repairOrderRepository
                .findByGarageIdAndStatus(garageId,
                    RepairOrder.RepairStatus.valueOf(status), pageable)
                .map(RepairOrderSummaryDto::from);
        }
        if (garageId != null) {
            return repairOrderRepository.findByGarageId(garageId, pageable)
                .map(RepairOrderSummaryDto::from);
        }
        return repairOrderRepository.findByCustomerId(customerId, pageable)
            .map(RepairOrderSummaryDto::from);
    }
}
