package com.twowheeler.workshop.repository.inventory;

import com.twowheeler.workshop.entity.inventory.Stock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockRepository extends JpaRepository<Stock, UUID> {

    Optional<Stock> findByPartIdAndGarageId(UUID partId, UUID garageId);
    Page<Stock> findByGarageId(UUID garageId, Pageable pageable);

    @Modifying
    @Query("UPDATE Stock s SET s.quantity = s.quantity - :qty, s.updatedAt = NOW() " +
           "WHERE s.part.id = :partId AND s.garageId = :garageId AND s.quantity >= :qty")
    int decrementStock(UUID partId, UUID garageId, int qty);
}
