package com.civicfix.dto;

import com.civicfix.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String email;
    private String name;
    private User.UserRole role;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
