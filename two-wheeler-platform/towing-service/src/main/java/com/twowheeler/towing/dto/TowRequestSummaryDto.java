package com.twowheeler.towing.dto;

import com.twowheeler.towing.entity.TowRequest;
import java.time.Instant;
import java.util.UUID;

public record TowRequestSummaryDto(
    UUID towRequestId,
    String status,
    String pickupAddress,
    Instant createdAt
) {
    public static TowRequestSummaryDto from(TowRequest t) {
        return new TowRequestSummaryDto(
            t.getId(), t.getStatus().name(), t.getPickupAddress(), t.getCreatedAt()
        );
    }
}
