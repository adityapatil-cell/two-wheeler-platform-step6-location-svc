package com.twowheeler.workshop.dto.repair;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import java.time.LocalDate;

@Data
public class UpdateStatusRequest {

    @NotBlank(message = "Status is required")
    @Pattern(regexp = "^(received|diagnosed|in_progress|waiting_parts|ready|delivered|cancelled)$",
             message = "Invalid repair status")
    private String status;

    private String notes;
    private LocalDate estimatedCompletionDate;
}
