package com.arzuro.pos.auth.dto;

import com.arzuro.pos.common.enums.Role;

public record LoginResponse(
        String token,
        Integer id,
        String name,
        String userName,
        String email,
        String phoneNumber,
        Role role
) {
}
