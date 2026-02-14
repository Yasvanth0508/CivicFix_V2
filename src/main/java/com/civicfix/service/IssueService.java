package com.civicfix.service;

import com.civicfix.dto.IssueDTO;
import com.civicfix.entity.*;
import com.civicfix.exception.ResourceNotFoundException;
import com.civicfix.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IssueService {
    
    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final IssueCategoryRepository issueCategoryRepository;
    private final LocationZoneRepository locationZoneRepository;
    private final OfficerRepository officerRepository;
    private final IssueStatusHistoryRepository statusHistoryRepository;
    
    @Transactional
    public IssueDTO createIssue(Long citizenId, IssueDTO dto) {
        User citizen = userRepository.findById(citizenId)
                .orElseThrow(() -> new ResourceNotFoundException("Citizen not found"));
        
        IssueCategory category = issueCategoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        
        // For now, use first zone (in production, detect from lat/lng)
        LocationZone zone = locationZoneRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No zones configured"));
        
        Issue issue = new Issue();
        issue.setCitizen(citizen);
        issue.setCategory(category);
        issue.setTitle(dto.getTitle());
        issue.setDescription(dto.getDescription());
        issue.setLatitude(dto.getLatitude());
        issue.setLongitude(dto.getLongitude());
        issue.setAddress(dto.getAddress());
        issue.setImageUrl(dto.getImageUrl());
        issue.setStatus(Issue.IssueStatus.REPORTED);
        issue.setLocationZone(zone);
        issue.setReportedAt(LocalDateTime.now());
        issue.setSlaBreach(false);
        issue.setPriority(Issue.IssuePriority.MEDIUM);
        
        Issue saved = issueRepository.save(issue);
        
        // Create status history
        createStatusHistory(saved, Issue.IssueStatus.REPORTED, citizen);
        
        return convertToDTO(saved);
    }
    
    public List<IssueDTO> getAllIssues() {
        return issueRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<IssueDTO> getCitizenIssues(Long citizenId) {
        return issueRepository.findByCitizenId(citizenId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<IssueDTO> getOfficerIssues(Long userId) {
        Officer officer = officerRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found for user"));
        return issueRepository.findByAssignedOfficerId(officer.getId()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public IssueDTO getIssueById(Long id) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found with id: " + id));
        return convertToDTO(issue);
    }
    
    @Transactional
    public IssueDTO assignIssue(Long issueId, Long officerId, Long adminId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found"));
        
        Officer officer = officerRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found"));
        
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin not found"));
        
        issue.setAssignedOfficer(officer);
        issue.setStatus(Issue.IssueStatus.ASSIGNED);
        issue.setAssignedAt(LocalDateTime.now());
        
        Issue updated = issueRepository.save(issue);
        createStatusHistory(updated, Issue.IssueStatus.ASSIGNED, admin);
        
        return convertToDTO(updated);
    }
    
    @Transactional
    public IssueDTO updateIssueStatus(Long issueId, Issue.IssueStatus newStatus, Long userId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        issue.setStatus(newStatus);
        
        if (newStatus == Issue.IssueStatus.IN_PROGRESS) {
            issue.setInProgressAt(LocalDateTime.now());
        } else if (newStatus == Issue.IssueStatus.RESOLVED) {
            issue.setResolvedAt(LocalDateTime.now());
        }
        
        Issue updated = issueRepository.save(issue);
        createStatusHistory(updated, newStatus, user);
        
        return convertToDTO(updated);
    }
    
    @Transactional
    public void deleteIssue(Long id) {
        if (!issueRepository.existsById(id)) {
            throw new ResourceNotFoundException("Issue not found with id: " + id);
        }
        issueRepository.deleteById(id);
    }
    
    private void createStatusHistory(Issue issue, Issue.IssueStatus status, User user) {
        IssueStatusHistory history = new IssueStatusHistory();
        history.setIssue(issue);
        history.setStatus(status);
        history.setChangedBy(user);
        history.setTimestamp(LocalDateTime.now());
        statusHistoryRepository.save(history);
    }
    
    private IssueDTO convertToDTO(Issue issue) {
        IssueDTO dto = new IssueDTO();
        dto.setId(issue.getId());
        dto.setTitle(issue.getTitle());
        dto.setDescription(issue.getDescription());
        dto.setCategoryId(issue.getCategory().getId());
        dto.setCategoryName(issue.getCategory().getName());
        dto.setLatitude(issue.getLatitude());
        dto.setLongitude(issue.getLongitude());
        dto.setAddress(issue.getAddress());
        dto.setImageUrl(issue.getImageUrl());
        dto.setStatus(issue.getStatus());
        dto.setCitizenId(issue.getCitizen().getId());
        dto.setCitizenName(issue.getCitizen().getName());
        
        if (issue.getAssignedOfficer() != null) {
            dto.setAssignedOfficerId(issue.getAssignedOfficer().getId());
            dto.setAssignedOfficerName(issue.getAssignedOfficer().getUser().getName());
        }
        
        dto.setLocationZoneId(issue.getLocationZone().getId());
        dto.setLocationZoneName(issue.getLocationZone().getName());
        dto.setReportedAt(issue.getReportedAt());
        dto.setAssignedAt(issue.getAssignedAt());
        dto.setInProgressAt(issue.getInProgressAt());
        dto.setResolvedAt(issue.getResolvedAt());
        dto.setSlaBreach(issue.getSlaBreach());
        dto.setPriority(issue.getPriority());
        
        return dto;
    }
}
