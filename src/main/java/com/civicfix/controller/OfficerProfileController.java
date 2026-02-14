package com.civicfix.controller;

import com.civicfix.entity.Officer;
import com.civicfix.entity.User;
import com.civicfix.repository.OfficerRepository;
import com.civicfix.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/officer")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OfficerProfileController {
    
    private final OfficerRepository officerRepository;
    private final UserRepository userRepository;
    
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getOfficerProfile(Authentication authentication) {
        User user = getCurrentUser(authentication);
        
        Officer officer = officerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Officer profile not found"));
        
        Map<String, Object> profile = new HashMap<>();
        profile.put("id", officer.getId());
        profile.put("email", user.getEmail());
        profile.put("name", user.getName());
        profile.put("departmentId", officer.getDepartment().getId());
        profile.put("departmentName", officer.getDepartment().getName());
        profile.put("locationZoneId", officer.getLocationZone().getId());
        profile.put("locationZoneName", officer.getLocationZone().getName());
        
        return ResponseEntity.ok(profile);
    }
    
    @GetMapping("/zone")
    public ResponseEntity<Map<String, Object>> getOfficerZone(Authentication authentication) {
        User user = getCurrentUser(authentication);
        
        Officer officer = officerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Officer profile not found"));
        
        Map<String, Object> zone = new HashMap<>();
        zone.put("id", officer.getLocationZone().getId());
        zone.put("name", officer.getLocationZone().getName());
        zone.put("boundaries", officer.getLocationZone().getBoundaries());
        
        return ResponseEntity.ok(zone);
    }
    
    @GetMapping("/department")
    public ResponseEntity<Map<String, Object>> getOfficerDepartment(Authentication authentication) {
        User user = getCurrentUser(authentication);
        
        Officer officer = officerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Officer profile not found"));
        
        Map<String, Object> department = new HashMap<>();
        department.put("id", officer.getDepartment().getId());
        department.put("name", officer.getDepartment().getName());
        department.put("description", officer.getDepartment().getDescription());
        
        return ResponseEntity.ok(department);
    }
    
    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
