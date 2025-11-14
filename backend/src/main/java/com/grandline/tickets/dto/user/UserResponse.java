package com.grandline.tickets.dto.user;

import com.grandline.tickets.model.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String email;
    private String name;
    private Role role;
    private Boolean active;
    private LocalDateTime createdAt;
}
