package com.twowheeler.towing.repository;

import com.twowheeler.towing.outbox.TowingOutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface TowingOutboxRepository extends JpaRepository<TowingOutboxEvent, UUID> {}
