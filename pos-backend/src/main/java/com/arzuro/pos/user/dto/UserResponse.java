package com.arzuro.pos.user.dto;

import com.arzuro.pos.common.enums.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Integer id,
        String name,
        String email,
        String userName,
        String phoneNumber,
        Role role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
