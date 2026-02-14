package com.civicfix.controller;

import com.civicfix.entity.Issue;
import com.civicfix.repository.DepartmentRepository;
import com.civicfix.repository.IssueRepository;
import com.civicfix.repository.OfficerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminDashboardController {
    
    private final IssueRepository issueRepository;
    private final DepartmentRepository departmentRepository;
    private final OfficerRepository officerRepository;
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        List<Issue> allIssues = issueRepository.findAll();
        
        long total = allIssues.size();
        long resolved = allIssues.stream()
                .filter(i -> i.getStatus() == Issue.IssueStatus.RESOLVED)
                .count();
        long pending = total - resolved;
        long slaBreaches = allIssues.stream()
                .filter(Issue::getSlaBreach)
                .count();
        
        double slaCompliance = total > 0 ? ((double)(total - slaBreaches) / total) * 100 : 100.0;
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalIssues", total);
        stats.put("resolved", resolved);
        stats.put("pending", pending);
        stats.put("slaBreaches", slaBreaches);
        stats.put("slaComplianceRate", String.format("%.2f%%", slaCompliance));
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/department-stats")
    public ResponseEntity<List<Map<String, Object>>> getDepartmentStats() {
        List<Map<String, Object>> stats = departmentRepository.findAll().stream()
                .map(dept -> {
                    List<Issue> deptIssues = issueRepository.findByCategoryDepartmentId(dept.getId());
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("departmentId", dept.getId());
                    stat.put("departmentName", dept.getName());
                    stat.put("totalIssues", deptIssues.size());
                    stat.put("resolved", deptIssues.stream()
                            .filter(i -> i.getStatus() == Issue.IssueStatus.RESOLVED)
                            .count());
                    stat.put("pending", deptIssues.stream()
                            .filter(i -> i.getStatus() != Issue.IssueStatus.RESOLVED)
                            .count());
                    return stat;
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/zone-stats")
    public ResponseEntity<List<Map<String, Object>>> getZoneStats() {
        List<Issue> allIssues = issueRepository.findAll();
        
        Map<Long, List<Issue>> issuesByZone = allIssues.stream()
                .collect(Collectors.groupingBy(i -> i.getLocationZone().getId()));
        
        List<Map<String, Object>> stats = issuesByZone.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("zoneId", entry.getKey());
                    stat.put("zoneName", entry.getValue().get(0).getLocationZone().getName());
                    stat.put("totalIssues", entry.getValue().size());
                    stat.put("resolved", entry.getValue().stream()
                            .filter(i -> i.getStatus() == Issue.IssueStatus.RESOLVED)
                            .count());
                    return stat;
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/officer-stats")
    public ResponseEntity<List<Map<String, Object>>> getOfficerStats() {
        List<com.civicfix.entity.Officer> officers = officerRepository.findAll();
        
        List<Map<String, Object>> stats = officers.stream()
                .map(officer -> {
                    List<Issue> officerIssues = issueRepository.findByAssignedOfficerId(officer.getId());
                    long resolvedCount = officerIssues.stream()
                            .filter(i -> i.getStatus() == Issue.IssueStatus.RESOLVED)
                            .count();
                    
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("officerId", officer.getId());
                    stat.put("officerName", officer.getUser().getName());
                    stat.put("departmentName", officer.getDepartment().getName());
                    stat.put("totalAssigned", officerIssues.size());
                    stat.put("resolved", resolvedCount);
                    stat.put("pending", officerIssues.size() - resolvedCount);
                    
                    return stat;
                })
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(stats);
    }
}
