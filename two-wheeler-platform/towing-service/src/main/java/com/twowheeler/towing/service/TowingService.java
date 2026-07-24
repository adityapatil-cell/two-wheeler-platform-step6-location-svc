package com.twowheeler.towing.service;

import com.twowheeler.common.exception.ApiException;
import com.twowheeler.towing.dto.*;
import com.twowheeler.towing.entity.*;
import com.twowheeler.towing.kafka.producer.TowingEventProducer;
import com.twowheeler.towing.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TowingService {

    private final TowRequestRepository towRequestRepository;
    private final TowDriverAssignmentRepository assignmentRepository;
    private final TowingEventProducer eventProducer;

    @Transactional
    public TowRequestDto requestTow(UUID customerId, CreateTowRequestRequest req) {
        TowRequest tow = TowRequest.builder()
            .customerId(customerId)
            .vehicleId(req.getVehicleId())
            .pickupLat(req.getPickupLat())
            .pickupLng(req.getPickupLng())
            .pickupAddress(req.getPickupAddress())
            .destinationGarageId(req.getDestinationGarageId())
            .description(req.getDescription())
            .status(TowRequest.TowStatus.pending)
            .build();

        TowRequest saved = towRequestRepository.save(tow);
        eventProducer.publishTowRequested(saved);

        log.info("Tow requested: towRequestId={} customerId={}", saved.getId(), customerId);
        return TowRequestDto.from(saved, null);
    }

    @Transactional
    public TowRequestDto assignDriver(UUID towRequestId, UUID driverId,
                                       String driverName, String driverPhone,
                                       int estimatedArrivalMins) {
        TowRequest tow = towRequestRepository.findById(towRequestId)
            .orElseThrow(() -> ApiException.notFound("TowRequest", towRequestId.toString()));

        if (tow.getStatus() != TowRequest.TowStatus.pending) {
            throw ApiException.conflict("INVALID_STATE",
                "Tow request is not pending, cannot assign driver");
        }

        TowDriverAssignment assignment = TowDriverAssignment.builder()
            .towRequest(tow)
            .driverId(driverId)
            .status(TowDriverAssignment.AssignmentStatus.assigned)
            .build();
        tow.getAssignments().add(assignment);
        tow.setStatus(TowRequest.TowStatus.driver_assigned);

        TowRequest saved = towRequestRepository.save(tow);
        eventProducer.publishDriverAssigned(saved, driverId, driverName, driverPhone, estimatedArrivalMins);

        log.info("Driver assigned: towRequestId={} driverId={}", towRequestId, driverId);
        return TowRequestDto.from(saved, driverName);
    }

    @Transactional
    public TowRequestDto acceptJob(UUID towRequestId, UUID driverId) {
        TowDriverAssignment assignment = assignmentRepository
            .findByTowRequestIdAndDriverId(towRequestId, driverId)
            .orElseThrow(() -> ApiException.notFound("TowDriverAssignment", towRequestId.toString()));

        assignment.setStatus(TowDriverAssignment.AssignmentStatus.accepted);
        assignment.setAcceptedAt(Instant.now());
        assignmentRepository.save(assignment);

        log.info("Job accepted: towRequestId={} driverId={}", towRequestId, driverId);
        return TowRequestDto.from(assignment.getTowRequest(), null);
    }

    @Transactional
    public TowRequestDto markPickedUp(UUID towRequestId, UUID driverId,
                                       MarkPickupRequest req) {
        TowRequest tow = towRequestRepository.findById(towRequestId)
            .orElseThrow(() -> ApiException.notFound("TowRequest", towRequestId.toString()));

        TowDriverAssignment assignment = assignmentRepository
            .findByTowRequestIdAndDriverId(towRequestId, driverId)
            .orElseThrow(() -> ApiException.notFound("TowDriverAssignment", towRequestId.toString()));

        assignment.setStatus(TowDriverAssignment.AssignmentStatus.picked_up);
        assignment.setPickedUpAt(Instant.now());
        assignmentRepository.save(assignment);

        tow.setStatus(TowRequest.TowStatus.picked_up);
        TowRequest saved = towRequestRepository.save(tow);

        log.info("Vehicle picked up: towRequestId={} driverId={}", towRequestId, driverId);
        return TowRequestDto.from(saved, null);
    }

    @Transactional
    public TowRequestDto markDroppedOff(UUID towRequestId, UUID driverId,
                                         MarkDropoffRequest req) {
        TowRequest tow = towRequestRepository.findById(towRequestId)
            .orElseThrow(() -> ApiException.notFound("TowRequest", towRequestId.toString()));

        TowDriverAssignment assignment = assignmentRepository
            .findByTowRequestIdAndDriverId(towRequestId, driverId)
            .orElseThrow(() -> ApiException.notFound("TowDriverAssignment", towRequestId.toString()));

        assignment.setStatus(TowDriverAssignment.AssignmentStatus.dropped_off);
        assignment.setDroppedOffAt(Instant.now());
        assignmentRepository.save(assignment);

        tow.setStatus(TowRequest.TowStatus.dropped_off);
        TowRequest saved = towRequestRepository.save(tow);

        // Isolated high-priority event — Workshop service consumes this
        eventProducer.publishDroppedOff(saved, driverId);

        log.info("Vehicle dropped off: towRequestId={} garageId={}",
            towRequestId, saved.getDestinationGarageId());
        return TowRequestDto.from(saved, null);
    }

    @Transactional
    public TowRequestDto cancelTow(UUID towRequestId, UUID customerId, String reason) {
        TowRequest tow = towRequestRepository.findById(towRequestId)
            .orElseThrow(() -> ApiException.notFound("TowRequest", towRequestId.toString()));

        if (!tow.getCustomerId().equals(customerId)) {
            throw ApiException.forbidden("You can only cancel your own tow requests");
        }
        if (tow.getStatus() == TowRequest.TowStatus.dropped_off
            || tow.getStatus() == TowRequest.TowStatus.completed) {
            throw ApiException.conflict("INVALID_STATE",
                "Cannot cancel a tow request that has already been completed");
        }

        tow.setStatus(TowRequest.TowStatus.cancelled);
        TowRequest saved = towRequestRepository.save(tow);
        eventProducer.publishCancelled(saved, "customer", reason);

        log.info("Tow cancelled: towRequestId={} reason={}", towRequestId, reason);
        return TowRequestDto.from(saved, null);
    }

    @Transactional(readOnly = true)
    public TowRequestDto getTowRequest(UUID towRequestId) {
        TowRequest tow = towRequestRepository.findByIdWithAssignments(towRequestId)
            .orElseThrow(() -> ApiException.notFound("TowRequest", towRequestId.toString()));
        return TowRequestDto.from(tow, null);
    }

    @Transactional(readOnly = true)
    public Page<TowRequestSummaryDto> listTowRequests(UUID customerId, String status, Pageable pageable) {
        if (status != null && "active".equals(status)) {
            List<TowRequest.TowStatus> activeStatuses = List.of(
                TowRequest.TowStatus.pending,
                TowRequest.TowStatus.driver_assigned,
                TowRequest.TowStatus.picked_up
            );
            return towRequestRepository
                .findByCustomerIdAndStatusIn(customerId, activeStatuses, pageable)
                .map(TowRequestSummaryDto::from);
        }
        return towRequestRepository.findByCustomerId(customerId, pageable)
            .map(TowRequestSummaryDto::from);
    }
}
