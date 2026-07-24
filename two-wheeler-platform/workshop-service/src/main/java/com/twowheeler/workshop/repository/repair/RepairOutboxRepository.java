package com.twowheeler.workshop.repository.repair;

import com.twowheeler.workshop.outbox.RepairOutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface RepairOutboxRepository extends JpaRepository<RepairOutboxEvent, UUID> {}
