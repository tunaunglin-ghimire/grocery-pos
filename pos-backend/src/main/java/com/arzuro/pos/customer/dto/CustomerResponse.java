package com.arzuro.pos.customer.dto;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String name,
        String phoneNumber,
        String address,
        String notes,
        LocalDateTime createdAt
) {}