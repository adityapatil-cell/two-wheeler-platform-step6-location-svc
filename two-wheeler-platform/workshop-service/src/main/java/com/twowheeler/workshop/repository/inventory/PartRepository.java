package com.twowheeler.workshop.repository.inventory;

import com.twowheeler.workshop.entity.inventory.Part;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface PartRepository extends JpaRepository<Part, UUID> {
    Page<Part> findByCategoryAndNameContainingIgnoreCase(
        String category, String name, Pageable pageable);
}
