package com.twowheeler.towing.repository;

import com.twowheeler.towing.entity.TowDriverVehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TowDriverVehicleRepository extends JpaRepository<TowDriverVehicle, UUID> {
    List<TowDriverVehicle> findByDriverId(UUID driverId);
}
