package com.twowheeler.towing.repository;

import com.twowheeler.towing.entity.TowDriverAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TowDriverAssignmentRepository extends JpaRepository<TowDriverAssignment, UUID> {
    Optional<TowDriverAssignment> findByTowRequestIdAndDriverId(UUID towRequestId, UUID driverId);
}
