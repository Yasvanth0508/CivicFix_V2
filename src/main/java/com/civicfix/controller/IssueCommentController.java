package com.civicfix.controller;

import com.civicfix.dto.IssueCommentDTO;
import com.civicfix.entity.User;
import com.civicfix.repository.UserRepository;
import com.civicfix.service.IssueCommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class IssueCommentController {
    
    private final IssueCommentService commentService;
    private final UserRepository userRepository;
    
    @PostMapping("/citizen/issues/{issueId}/comments")
    public ResponseEntity<IssueCommentDTO> addCitizenComment(
            @PathVariable Long issueId,
            Authentication authentication,
            @Valid @RequestBody IssueCommentDTO dto) {
        User user = getCurrentUser(authentication);
        IssueCommentDTO created = commentService.addComment(issueId, user.getId(), dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    @GetMapping("/citizen/issues/{issueId}/comments")
    public ResponseEntity<List<IssueCommentDTO>> getCitizenIssueComments(@PathVariable Long issueId) {
        List<IssueCommentDTO> comments = commentService.getIssueComments(issueId);
        return ResponseEntity.ok(comments);
    }
    
    @PostMapping("/officer/issues/{issueId}/comments")
    public ResponseEntity<IssueCommentDTO> addOfficerComment(
            @PathVariable Long issueId,
            Authentication authentication,
            @Valid @RequestBody IssueCommentDTO dto) {
        User user = getCurrentUser(authentication);
        IssueCommentDTO created = commentService.addComment(issueId, user.getId(), dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    private User getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
