package com.arzuro.pos.user.dto;

import com.arzuro.pos.common.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank
        String name,
        @Email
        @NotBlank
        String email,
        @NotBlank
        String userName,
        @NotBlank
        @Size(max = 11)
        String phoneNumber,
        @NotBlank
        String password,
        Role role
) {
}
