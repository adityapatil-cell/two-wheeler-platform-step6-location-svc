package com.twowheeler.workshop.repository.repair;

import com.twowheeler.workshop.entity.repair.RepairOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepairOrderRepository extends JpaRepository<RepairOrder, UUID> {

    Page<RepairOrder> findByGarageId(UUID garageId, Pageable pageable);
    Page<RepairOrder> findByCustomerId(UUID customerId, Pageable pageable);
    Page<RepairOrder> findByGarageIdAndStatus(UUID garageId,
        RepairOrder.RepairStatus status, Pageable pageable);
    Optional<RepairOrder> findByTowingRequestId(UUID towingRequestId);

    @Query("SELECT r FROM RepairOrder r LEFT JOIN FETCH r.statusHistory " +
           "LEFT JOIN FETCH r.partsUsed WHERE r.id = :id")
    Optional<RepairOrder> findByIdWithDetails(UUID id);
}
