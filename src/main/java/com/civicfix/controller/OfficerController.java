package com.civicfix.controller;

import com.civicfix.dto.OfficerDTO;
import com.civicfix.service.OfficerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/officers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OfficerController {
    
    private final OfficerService officerService;
    
    @PostMapping
    public ResponseEntity<OfficerDTO> createOfficer(@Valid @RequestBody OfficerDTO dto) {
        OfficerDTO created = officerService.createOfficer(dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<List<OfficerDTO>> getAllOfficers(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long zoneId) {
        List<OfficerDTO> officers;
        
        if (departmentId != null) {
            officers = officerService.getOfficersByDepartment(departmentId);
        } else if (zoneId != null) {
            officers = officerService.getOfficersByZone(zoneId);
        } else {
            officers = officerService.getAllOfficers();
        }
        
        return ResponseEntity.ok(officers);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<OfficerDTO> getOfficerById(@PathVariable Long id) {
        OfficerDTO officer = officerService.getOfficerById(id);
        return ResponseEntity.ok(officer);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<OfficerDTO> updateOfficer(
            @PathVariable Long id,
            @Valid @RequestBody OfficerDTO dto) {
        OfficerDTO updated = officerService.updateOfficer(id, dto);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOfficer(@PathVariable Long id) {
        officerService.deleteOfficer(id);
        return ResponseEntity.noContent().build();
    }
}
