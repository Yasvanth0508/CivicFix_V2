package com.civicfix.controller;

import com.civicfix.dto.IssueDTO;
import com.civicfix.entity.Issue;
import com.civicfix.entity.Officer;
import com.civicfix.entity.User;
import com.civicfix.repository.IssueRepository;
import com.civicfix.repository.OfficerRepository;
import com.civicfix.repository.UserRepository;
import com.civicfix.service.IssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/officer/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OfficerDashboardController {
    
    private final OfficerRepository officerRepository;
    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final IssueService issueService;
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getOfficerStats(Authentication authentication) {
        User user = getCurrentUser(authentication);
        Officer officer = officerRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Officer not found"));
        
        List<Issue> allIssues = issueRepository.findByAssignedOfficerId(officer.getId());
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime todayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime weekStart = now.minusWeeks(1);
        
        long assigned = allIssues.stream()
                .filter(i -> i.getStatus() == Issue.IssueStatus.ASSIGNED)
                .count();
        
        long inProgress = allIssues.stream()
                .filter(i -> i.getStatus() == Issue.IssueStatus.IN_PROGRESS)
                .count();
        
        long resolvedToday = allIssues.stream()
                .filter(i -> i.getStatus() == Issue.IssueStatus.RESOLVED)
                .filter(i -> i.getResolvedAt() != null && i.getResolvedAt().isAfter(todayStart))
                .count();
        
        long resolvedThisWeek = allIssues.stream()
                .filter(i -> i.getStatus() == Issue.IssueStatus.RESOLVED)
                .filter(i -> i.getResolvedAt() != null && i.getResolvedAt().isAfter(weekStart))
                .count();
        
        long slaBreaches = allIssues.stream()
                .filter(Issue::getSlaBreach)
                .count();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("assigned", assigned);
        stats.put("inProgress", inProgress);
        stats.put("resolvedToday", resolvedToday);
        stats.put("resolvedThisWeek", resolvedThisWeek);
        stats.put("slaBreaches", slaBreaches);
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/priority-queue")
    public ResponseEntity<List<IssueDTO>> getPriorityQueue(Authentication authentication) {
        User user = getCurrentUser(authentication);
        
        List<IssueDTO> issues = issueService.getOfficerIssues(user.getId());
        
        // Sort by SLA breach first, then by reported time
        List<IssueDTO> prioritized = issues.stream()
                .filter(i -> i.getStatus() != Issue.IssueStatus.RESOLVED)
                .sorted(Comparator
                        .comparing(IssueDTO::getSlaBreach, Comparator.reverseOrder())
                        .thenComparing(IssueDTO::getReportedAt))
                .limit(20)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(prioritized);
    }
    
    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
