package com.twowheeler.towing.dto;

import com.twowheeler.towing.entity.TowRequest;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TowRequestDto(
    UUID towRequestId,
    String status,
    UUID customerId,
    UUID vehicleId,
    BigDecimal pickupLat,
    BigDecimal pickupLng,
    String pickupAddress,
    UUID destinationGarageId,
    String assignedDriverName,
    Instant createdAt,
    Instant updatedAt
) {
    public static TowRequestDto from(TowRequest t, String driverName) {
        return new TowRequestDto(
            t.getId(), t.getStatus().name(), t.getCustomerId(),
            t.getVehicleId(), t.getPickupLat(), t.getPickupLng(),
            t.getPickupAddress(), t.getDestinationGarageId(),
            driverName, t.getCreatedAt(), t.getUpdatedAt()
        );
    }
}
