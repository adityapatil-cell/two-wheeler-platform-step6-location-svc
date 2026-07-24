package com.twowheeler.workshop.controller.garage;

import com.twowheeler.common.exception.ApiException;
import com.twowheeler.workshop.entity.garage.Garage;
import com.twowheeler.workshop.repository.garage.GarageRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/garages")
@RequiredArgsConstructor
@Tag(name = "Garages", description = "Garage information")
public class GarageController {

    private final GarageRepository garageRepository;

    @GetMapping("/{id}")
    @Operation(summary = "Get garage details — public")
    public ResponseEntity<Map<String, Object>> getGarage(@PathVariable UUID id) {
        Garage garage = garageRepository.findById(id)
            .orElseThrow(() -> ApiException.notFound("Garage", id.toString()));

        long availableBays = garage.getBays().stream()
            .filter(b -> b.getStatus().name().equals("available")).count();
        long activeMechanics = garage.getMechanics().stream()
            .filter(m -> m.getStatus().name().equals("active")).count();

        return ResponseEntity.ok(Map.of(
            "garageId", garage.getId(),
            "name", garage.getName(),
            "address", garage.getAddress(),
            "phone", garage.getPhone(),
            "availableBays", availableBays,
            "activeMechanics", activeMechanics,
            "status", garage.getStatus().name()
        ));
    }
}
