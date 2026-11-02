package com.arzuro.pos.customer.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String name,
        String phoneNumber,
        String address,
        String notes,
        BigDecimal creditLimit,
        LocalDateTime createdAt
) {}