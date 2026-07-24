package com.twowheeler.workshop.dto.repair;

import com.twowheeler.workshop.entity.repair.RepairOrder;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RepairTrackDto(
    UUID repairOrderId,
    String currentStatus,
    LocalDate estimatedCompletion,
    List<StatusHistoryDto> timeline
) {
    public static RepairTrackDto from(RepairOrder o) {
        return new RepairTrackDto(
            o.getId(),
            o.getStatus().name(),
            o.getEstimatedCompletion(),
            o.getStatusHistory().stream().map(StatusHistoryDto::from).toList()
        );
    }
}
