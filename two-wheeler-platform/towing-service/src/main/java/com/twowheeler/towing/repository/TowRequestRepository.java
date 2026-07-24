package com.twowheeler.towing.repository;

import com.twowheeler.towing.entity.TowRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TowRequestRepository extends JpaRepository<TowRequest, UUID> {

    Page<TowRequest> findByCustomerId(UUID customerId, Pageable pageable);

    Page<TowRequest> findByCustomerIdAndStatusIn(UUID customerId,
        java.util.List<TowRequest.TowStatus> statuses, Pageable pageable);

    @Query("SELECT t FROM TowRequest t LEFT JOIN FETCH t.assignments WHERE t.id = :id")
    Optional<TowRequest> findByIdWithAssignments(UUID id);
}
