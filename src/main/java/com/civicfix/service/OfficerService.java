package com.civicfix.service;

import com.civicfix.dto.OfficerDTO;
import com.civicfix.entity.Department;
import com.civicfix.entity.LocationZone;
import com.civicfix.entity.Officer;
import com.civicfix.entity.User;
import com.civicfix.exception.ResourceNotFoundException;
import com.civicfix.repository.DepartmentRepository;
import com.civicfix.repository.LocationZoneRepository;
import com.civicfix.repository.OfficerRepository;
import com.civicfix.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OfficerService {
    
    private final OfficerRepository officerRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final LocationZoneRepository locationZoneRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Transactional
    public OfficerDTO createOfficer(OfficerDTO dto) {
        // Create user account first
        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setRole(User.UserRole.OFFICER);
        user.setIsActive(true);
        User savedUser = userRepository.save(user);
        
        // Get department and zone
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + dto.getDepartmentId()));
        
        LocationZone zone = locationZoneRepository.findById(dto.getLocationZoneId())
                .orElseThrow(() -> new ResourceNotFoundException("Zone not found with id: " + dto.getLocationZoneId()));
        
        // Create officer record
        Officer officer = new Officer();
        officer.setUser(savedUser);
        officer.setDepartment(department);
        officer.setLocationZone(zone);
        
        Officer saved = officerRepository.save(officer);
        return convertToDTO(saved);
    }
    
    public List<OfficerDTO> getAllOfficers() {
        return officerRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<OfficerDTO> getOfficersByDepartment(Long departmentId) {
        return officerRepository.findByDepartmentId(departmentId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<OfficerDTO> getOfficersByZone(Long zoneId) {
        return officerRepository.findByLocationZoneId(zoneId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public OfficerDTO getOfficerById(Long id) {
        Officer officer = officerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found with id: " + id));
        return convertToDTO(officer);
    }
    
    @Transactional
    public OfficerDTO updateOfficer(Long id, OfficerDTO dto) {
        Officer officer = officerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found with id: " + id));
        
        if (dto.getDepartmentId() != null) {
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            officer.setDepartment(department);
        }
        
        if (dto.getLocationZoneId() != null) {
            LocationZone zone = locationZoneRepository.findById(dto.getLocationZoneId())
                    .orElseThrow(() -> new ResourceNotFoundException("Zone not found"));
            officer.setLocationZone(zone);
        }
        
        Officer updated = officerRepository.save(officer);
        return convertToDTO(updated);
    }
    
    @Transactional
    public void deleteOfficer(Long id) {
        Officer officer = officerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found with id: " + id));
        
        // Deactivate user account
        User user = officer.getUser();
        user.setIsActive(false);
        userRepository.save(user);
    }
    
    private OfficerDTO convertToDTO(Officer officer) {
        OfficerDTO dto = new OfficerDTO();
        dto.setId(officer.getId());
        dto.setEmail(officer.getUser().getEmail());
        dto.setName(officer.getUser().getName());
        dto.setDepartmentId(officer.getDepartment().getId());
        dto.setDepartmentName(officer.getDepartment().getName());
        dto.setLocationZoneId(officer.getLocationZone().getId());
        dto.setLocationZoneName(officer.getLocationZone().getName());
        return dto;
    }
}
