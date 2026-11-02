package com.arzuro.pos.customer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CustomerRequest(

        @NotBlank
        @Size(max = 120)
        String name,

        @Size(max = 30)
        String phoneNumber,

        @Size(max = 255)
        String address,

        @Size(max = 500)
        String notes,

        @NotBlank
        BigDecimal creditLimit
) {}