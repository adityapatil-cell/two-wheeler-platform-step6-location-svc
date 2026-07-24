package com.twowheeler.towing.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class CreateTowRequestRequest {

    private UUID vehicleId;

    @NotNull(message = "Pickup latitude is required")
    private BigDecimal pickupLat;

    @NotNull(message = "Pickup longitude is required")
    private BigDecimal pickupLng;

    @NotBlank(message = "Pickup address is required")
    private String pickupAddress;

    @NotNull(message = "Destination garage is required")
    private UUID destinationGarageId;

    private String description;
}
