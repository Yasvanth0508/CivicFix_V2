package com.civicfix.controller;

import com.civicfix.dto.IssueDTO;
import com.civicfix.entity.Issue;
import com.civicfix.entity.User;
import com.civicfix.repository.UserRepository;
import com.civicfix.service.IssueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class IssueController {
    
    private final IssueService issueService;
    private final UserRepository userRepository;
    
    // Citizen endpoints
    @PostMapping("/citizen/issues")
    public ResponseEntity<IssueDTO> createIssue(
            Authentication authentication,
            @Valid @RequestBody IssueDTO dto) {
        User user = getCurrentUser(authentication);
        IssueDTO created = issueService.createIssue(user.getId(), dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    @GetMapping("/citizen/issues")
    public ResponseEntity<List<IssueDTO>> getCitizenIssues(Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<IssueDTO> issues = issueService.getCitizenIssues(user.getId());
        return ResponseEntity.ok(issues);
    }
    
    @GetMapping("/citizen/issues/{id}")
    public ResponseEntity<IssueDTO> getIssueById(@PathVariable Long id) {
        IssueDTO issue = issueService.getIssueById(id);
        return ResponseEntity.ok(issue);
    }
    
    @DeleteMapping("/citizen/issues/{id}")
    public ResponseEntity<Void> deleteIssue(@PathVariable Long id) {
        issueService.deleteIssue(id);
        return ResponseEntity.noContent().build();
    }
    
    // Officer endpoints
    @GetMapping("/officer/issues")
    public ResponseEntity<List<IssueDTO>> getOfficerIssues(Authentication authentication) {
        User user = getCurrentUser(authentication);
        List<IssueDTO> issues = issueService.getOfficerIssues(user.getId());
        return ResponseEntity.ok(issues);
    }
    
    @PatchMapping("/officer/issues/{id}/status")
    public ResponseEntity<IssueDTO> updateIssueStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate,
            Authentication authentication) {
        User user = getCurrentUser(authentication);
        String statusStr = statusUpdate.get("status");
        Issue.IssueStatus status = Issue.IssueStatus.valueOf(statusStr);
        IssueDTO updated = issueService.updateIssueStatus(id, status, user.getId());
        return ResponseEntity.ok(updated);
    }
    
    // Admin endpoints
    @GetMapping("/admin/issues")
    public ResponseEntity<List<IssueDTO>> getAllIssues() {
        List<IssueDTO> issues = issueService.getAllIssues();
        return ResponseEntity.ok(issues);
    }
    
    @PatchMapping("/admin/issues/{id}/reassign")
    public ResponseEntity<IssueDTO> reassignIssue(
            @PathVariable Long id,
            @RequestBody Map<String, Long> reassignRequest,
            Authentication authentication) {
        User admin = getCurrentUser(authentication);
        Long officerId = reassignRequest.get("officer_id");
        IssueDTO updated = issueService.assignIssue(id, officerId, admin.getId());
        return ResponseEntity.ok(updated);
    }
    
    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
