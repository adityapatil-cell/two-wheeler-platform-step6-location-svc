package com.twowheeler.workshop.controller.repair;

import com.twowheeler.workshop.dto.repair.*;
import com.twowheeler.workshop.service.repair.RepairService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/repairs")
@RequiredArgsConstructor
@Tag(name = "Repairs", description = "Repair order management and tracking")
public class RepairController {

    private final RepairService repairService;

    @PostMapping
    @PreAuthorize("hasRole('GARAGE_STAFF')")
    @Operation(summary = "Create a new repair order — garage staff only")
    public ResponseEntity<RepairOrderDto> createRepairOrder(
            @RequestHeader("X-User-Id") String mechanicId,
            @Valid @RequestBody CreateRepairOrderRequest request) {
        return ResponseEntity.ok(
            repairService.createRepairOrder(request, UUID.fromString(mechanicId)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','GARAGE_STAFF')")
    @Operation(summary = "Get repair order details")
    public ResponseEntity<RepairOrderDto> getRepairOrder(@PathVariable UUID id) {
        return ResponseEntity.ok(repairService.getRepairOrder(id));
    }

    @GetMapping("/{id}/track")
    @PreAuthorize("hasAnyRole('CUSTOMER','GARAGE_STAFF')")
    @Operation(summary = "Fast repair status tracking — CQRS read model")
    public ResponseEntity<RepairTrackDto> trackRepairOrder(@PathVariable UUID id) {
        return ResponseEntity.ok(repairService.trackRepairOrder(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('GARAGE_STAFF')")
    @Operation(summary = "Update repair status — garage staff only")
    public ResponseEntity<RepairOrderDto> updateStatus(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") String changedBy,
            @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(
            repairService.updateStatus(id, request, UUID.fromString(changedBy)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER','GARAGE_STAFF')")
    @Operation(summary = "List repair orders — filtered by garage (staff) or customer")
    public ResponseEntity<Page<RepairOrderSummaryDto>> listRepairOrders(
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader("X-User-Role") String role,
            @RequestHeader(value = "X-Garage-Id", required = false) String garageId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        UUID garageUuid   = garageId != null && !garageId.isBlank()
            ? UUID.fromString(garageId) : null;
        UUID customerUuid = "ROLE_CUSTOMER".equals(role)
            ? UUID.fromString(userId) : null;

        return ResponseEntity.ok(repairService.listRepairOrders(
            garageUuid, customerUuid, status, PageRequest.of(page, size)));
    }
}
