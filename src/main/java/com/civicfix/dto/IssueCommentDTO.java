package com.civicfix.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IssueCommentDTO {
    private Long id;
    
    @NotBlank(message = "Comment text is required")
    private String commentText;
    
    private Long issueId;
    private Long userId;
    private String userName;
    private LocalDateTime createdAt;
}
