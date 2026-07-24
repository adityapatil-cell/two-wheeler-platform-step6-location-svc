package com.twowheeler.platform.repository.billing;

import com.twowheeler.platform.entity.billing.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {
    Page<Invoice> findByCustomerId(UUID customerId, Pageable pageable);
    Page<Invoice> findByCustomerIdAndReferenceType(UUID customerId,
        Invoice.ReferenceType referenceType, Pageable pageable);
}
