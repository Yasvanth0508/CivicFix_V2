package com.civicfix.service;

import com.civicfix.dto.LocationZoneDTO;
import com.civicfix.entity.LocationZone;
import com.civicfix.exception.ResourceNotFoundException;
import com.civicfix.repository.LocationZoneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LocationZoneService {
    
    private final LocationZoneRepository locationZoneRepository;
    
    @Transactional
    public LocationZoneDTO createZone(LocationZoneDTO dto) {
        LocationZone zone = new LocationZone();
        zone.setName(dto.getName());
        zone.setBoundaries(dto.getBoundaries());
        
        LocationZone saved = locationZoneRepository.save(zone);
        return convertToDTO(saved);
    }
    
    public List<LocationZoneDTO> getAllZones() {
        return locationZoneRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public LocationZoneDTO getZoneById(Long id) {
        LocationZone zone = locationZoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zone not found with id: " + id));
        return convertToDTO(zone);
    }
    
    @Transactional
    public LocationZoneDTO updateZone(Long id, LocationZoneDTO dto) {
        LocationZone zone = locationZoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zone not found with id: " + id));
        
        if (dto.getName() != null) {
            zone.setName(dto.getName());
        }
        if (dto.getBoundaries() != null) {
            zone.setBoundaries(dto.getBoundaries());
        }
        
        LocationZone updated = locationZoneRepository.save(zone);
        return convertToDTO(updated);
    }
    
    @Transactional
    public void deleteZone(Long id) {
        if (!locationZoneRepository.existsById(id)) {
            throw new ResourceNotFoundException("Zone not found with id: " + id);
        }
        locationZoneRepository.deleteById(id);
    }
    
    private LocationZoneDTO convertToDTO(LocationZone zone) {
        LocationZoneDTO dto = new LocationZoneDTO();
        dto.setId(zone.getId());
        dto.setName(zone.getName());
        dto.setBoundaries(zone.getBoundaries());
        return dto;
    }
}
