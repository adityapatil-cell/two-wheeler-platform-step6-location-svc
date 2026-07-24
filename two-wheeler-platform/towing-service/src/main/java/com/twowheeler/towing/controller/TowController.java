package com.twowheeler.towing.controller;

import com.twowheeler.towing.dto.*;
import com.twowheeler.towing.service.TowingService;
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
@RequestMapping("/api/v1/tow")
@RequiredArgsConstructor
@Tag(name = "Towing", description = "Roadside towing request and dispatch")
public class TowController {

    private final TowingService towingService;

    @PostMapping("/request")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Customer requests a tow")
    public ResponseEntity<TowRequestDto> requestTow(
            @RequestHeader("X-User-Id") String customerId,
            @Valid @RequestBody CreateTowRequestRequest request) {
        return ResponseEntity.ok(
            towingService.requestTow(UUID.fromString(customerId), request));
    }

    @GetMapping("/request/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','GARAGE_STAFF')")
    @Operation(summary = "Get tow request status and driver details")
    public ResponseEntity<TowRequestDto> getTowRequest(@PathVariable UUID id) {
        return ResponseEntity.ok(towingService.getTowRequest(id));
    }

    @GetMapping("/requests")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "List tow requests for current customer")
    public ResponseEntity<Page<TowRequestSummaryDto>> listTowRequests(
            @RequestHeader("X-User-Id") String customerId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(towingService.listTowRequests(
            UUID.fromString(customerId), status, PageRequest.of(page, size)));
    }

    @PostMapping("/request/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Customer cancels a tow request")
    public ResponseEntity<TowRequestDto> cancelTow(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") String customerId,
            @Valid @RequestBody CancelTowRequest request) {
        return ResponseEntity.ok(
            towingService.cancelTow(id, UUID.fromString(customerId), request.getReason()));
    }

    @PutMapping("/request/{id}/accept")
    @PreAuthorize("hasRole('TOW_DRIVER')")
    @Operation(summary = "Tow driver accepts an assigned job")
    public ResponseEntity<TowRequestDto> acceptJob(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") String driverId) {
        return ResponseEntity.ok(
            towingService.acceptJob(id, UUID.fromString(driverId)));
    }

    @PutMapping("/request/{id}/pickup")
    @PreAuthorize("hasRole('TOW_DRIVER')")
    @Operation(summary = "Driver marks vehicle as picked up")
    public ResponseEntity<TowRequestDto> markPickedUp(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") String driverId,
            @Valid @RequestBody MarkPickupRequest request) {
        return ResponseEntity.ok(
            towingService.markPickedUp(id, UUID.fromString(driverId), request));
    }

    @PutMapping("/request/{id}/dropoff")
    @PreAuthorize("hasRole('TOW_DRIVER')")
    @Operation(summary = "Driver marks vehicle as dropped off at garage")
    public ResponseEntity<TowRequestDto> markDroppedOff(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") String driverId,
            @Valid @RequestBody MarkDropoffRequest request) {
        return ResponseEntity.ok(
            towingService.markDroppedOff(id, UUID.fromString(driverId), request));
    }

    // Internal endpoint — called by dispatch logic to assign nearest driver
    @PutMapping("/request/{id}/assign")
    @PreAuthorize("hasRole('GARAGE_STAFF')")
    @Operation(summary = "Assign a driver to a tow request — internal dispatch")
    public ResponseEntity<TowRequestDto> assignDriver(
            @PathVariable UUID id,
            @RequestParam UUID driverId,
            @RequestParam String driverName,
            @RequestParam String driverPhone,
            @RequestParam int estimatedArrivalMins) {
        return ResponseEntity.ok(
            towingService.assignDriver(id, driverId, driverName, driverPhone, estimatedArrivalMins));
    }
}
