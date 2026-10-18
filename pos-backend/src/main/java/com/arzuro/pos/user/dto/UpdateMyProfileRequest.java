package com.arzuro.pos.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateMyProfileRequest(
        @NotBlank @Size(max = 50) String name,
        @NotBlank @Email @Size(max = 50) String email,
        @NotBlank @Size(max = 11) String phoneNumber
) {}
