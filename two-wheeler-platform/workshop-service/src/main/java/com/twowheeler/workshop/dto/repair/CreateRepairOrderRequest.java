package com.twowheeler.workshop.dto.repair;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class CreateRepairOrderRequest {

    @NotBlank(message = "Registration number is required")
    private String registrationNumber;

    @NotBlank(message = "Make is required")
    private String make;

    @NotBlank(message = "Model is required")
    private String model;

    @NotNull(message = "Year is required")
    @Min(value = 1990, message = "Year must be 1990 or later")
    private Integer year;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Garage ID is required")
    private UUID garageId;

    private UUID bayId;
    private UUID towingRequestId;

    private String description;

    @DecimalMin(value = "0.0", message = "Estimated cost must be positive")
    private BigDecimal estimatedCost;
}
