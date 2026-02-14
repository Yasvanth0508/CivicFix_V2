package com.civicfix.controller;

import com.civicfix.dto.LocationZoneDTO;
import com.civicfix.service.LocationZoneService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/zones")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LocationZoneController {
    
    private final LocationZoneService zoneService;
    
    @PostMapping
    public ResponseEntity<LocationZoneDTO> createZone(@Valid @RequestBody LocationZoneDTO dto) {
        LocationZoneDTO created = zoneService.createZone(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<List<LocationZoneDTO>> getAllZones() {
        List<LocationZoneDTO> zones = zoneService.getAllZones();
        return ResponseEntity.ok(zones);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<LocationZoneDTO> getZoneById(@PathVariable Long id) {
        LocationZoneDTO zone = zoneService.getZoneById(id);
        return ResponseEntity.ok(zone);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<LocationZoneDTO> updateZone(
            @PathVariable Long id,
            @Valid @RequestBody LocationZoneDTO dto) {
        LocationZoneDTO updated = zoneService.updateZone(id, dto);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteZone(@PathVariable Long id) {
        zoneService.deleteZone(id);
        return ResponseEntity.noContent().build();
    }
}
