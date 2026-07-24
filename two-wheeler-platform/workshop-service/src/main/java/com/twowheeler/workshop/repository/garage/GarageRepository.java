package com.twowheeler.workshop.repository.garage;

import com.twowheeler.workshop.entity.garage.Garage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface GarageRepository extends JpaRepository<Garage, UUID> {}
