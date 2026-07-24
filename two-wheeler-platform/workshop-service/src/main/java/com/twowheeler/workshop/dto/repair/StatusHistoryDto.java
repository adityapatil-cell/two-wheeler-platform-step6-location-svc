package com.twowheeler.workshop.dto.repair;

import com.twowheeler.workshop.entity.repair.RepairStatusHistory;
import java.time.Instant;

public record StatusHistoryDto(
    String status,
    String notes,
    Instant changedAt
) {
    public static StatusHistoryDto from(RepairStatusHistory h) {
        return new StatusHistoryDto(
            h.getStatus(),
            h.getNotes(),
            h.getCreatedAt()
        );
    }
}
