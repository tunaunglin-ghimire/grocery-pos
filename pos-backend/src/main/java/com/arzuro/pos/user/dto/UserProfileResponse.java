package com.arzuro.pos.user.dto;

import com.arzuro.pos.common.enums.Role;

public record UserProfileResponse(
        Integer id,
        String userName,
        String name,
        String email,
        Role role,
        String phoneNumber
) {
}
