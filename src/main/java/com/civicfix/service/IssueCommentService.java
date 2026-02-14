package com.civicfix.service;

import com.civicfix.dto.IssueCommentDTO;
import com.civicfix.entity.Issue;
import com.civicfix.entity.IssueComment;
import com.civicfix.entity.User;
import com.civicfix.exception.ResourceNotFoundException;
import com.civicfix.repository.IssueCommentRepository;
import com.civicfix.repository.IssueRepository;
import com.civicfix.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IssueCommentService {
    
    private final IssueCommentRepository commentRepository;
    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public IssueCommentDTO addComment(Long issueId, Long userId, IssueCommentDTO dto) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found"));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        IssueComment comment = new IssueComment();
        comment.setIssue(issue);
        comment.setUser(user);
        comment.setCommentText(dto.getCommentText());
        
        IssueComment saved = commentRepository.save(comment);
        return convertToDTO(saved);
    }
    
    public List<IssueCommentDTO> getIssueComments(Long issueId) {
        return commentRepository.findByIssueIdOrderByCreatedAtAsc(issueId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    private IssueCommentDTO convertToDTO(IssueComment comment) {
        IssueCommentDTO dto = new IssueCommentDTO();
        dto.setId(comment.getId());
        dto.setCommentText(comment.getCommentText());
        dto.setIssueId(comment.getIssue().getId());
        dto.setUserId(comment.getUser().getId());
        dto.setUserName(comment.getUser().getName());
        dto.setCreatedAt(comment.getCreatedAt());
        return dto;
    }
}
