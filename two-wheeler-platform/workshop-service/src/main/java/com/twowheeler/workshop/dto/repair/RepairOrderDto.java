package com.twowheeler.workshop.dto.repair;

import com.twowheeler.workshop.entity.repair.RepairOrder;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RepairOrderDto(
    UUID id, UUID vehicleId, String registrationNumber,
    UUID customerId, UUID garageId, UUID mechanicId,
    UUID towingRequestId, String status,
    String description, BigDecimal estimatedCost,
    BigDecimal finalCost, LocalDate estimatedCompletion,
    List<StatusHistoryDto> statusHistory,
    Instant createdAt, Instant updatedAt
) {
    public static RepairOrderDto from(RepairOrder o) {
        return new RepairOrderDto(
            o.getId(), o.getVehicle().getId(),
            o.getVehicle().getRegistrationNumber(),
            o.getCustomerId(), o.getGarageId(), o.getMechanicId(),
            o.getTowingRequestId(), o.getStatus().name(),
            o.getDescription(), o.getEstimatedCost(), o.getFinalCost(),
            o.getEstimatedCompletion(),
            o.getStatusHistory().stream().map(StatusHistoryDto::from).toList(),
            o.getCreatedAt(), o.getUpdatedAt()
        );
    }
}
