package com.twowheeler.workshop.dto.repair;

import com.twowheeler.workshop.entity.repair.RepairOrder;
import java.time.Instant;
import java.util.UUID;

public record RepairOrderSummaryDto(
    UUID id, String registrationNumber, String make, String model,
    UUID customerId, UUID garageId, String status, Instant createdAt
) {
    public static RepairOrderSummaryDto from(RepairOrder o) {
        return new RepairOrderSummaryDto(
            o.getId(), o.getVehicle().getRegistrationNumber(),
            o.getVehicle().getMake(), o.getVehicle().getModel(),
            o.getCustomerId(), o.getGarageId(),
            o.getStatus().name(), o.getCreatedAt()
        );
    }
}
