package com.civicfix.controller;

import com.civicfix.dto.IssueCategoryDTO;
import com.civicfix.repository.IssueRepository;
import com.civicfix.service.IssueCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/citizen")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CitizenController {
    
    private final IssueCategoryService categoryService;
    private final IssueRepository issueRepository;
    
    @GetMapping("/categories")
    public ResponseEntity<List<IssueCategoryDTO>> getAllCategories() {
        List<IssueCategoryDTO> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }
    
    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats(@RequestParam Long citizenId) {
        List<com.civicfix.entity.Issue> issues = issueRepository.findByCitizenId(citizenId);
        
        long total = issues.size();
        long reported = issues.stream()
                .filter(i -> i.getStatus() == com.civicfix.entity.Issue.IssueStatus.REPORTED)
                .count();
        long assigned = issues.stream()
                .filter(i -> i.getStatus() == com.civicfix.entity.Issue.IssueStatus.ASSIGNED)
                .count();
        long inProgress = issues.stream()
                .filter(i -> i.getStatus() == com.civicfix.entity.Issue.IssueStatus.IN_PROGRESS)
                .count();
        long resolved = issues.stream()
                .filter(i -> i.getStatus() == com.civicfix.entity.Issue.IssueStatus.RESOLVED)
                .count();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("reported", reported);
        stats.put("assigned", assigned);
        stats.put("inProgress", inProgress);
        stats.put("resolved", resolved);
        
        return ResponseEntity.ok(stats);
    }
}
