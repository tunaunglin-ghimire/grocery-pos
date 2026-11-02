package com.arzuro.pos.cart.dto;

import com.arzuro.pos.sale.dto.SaleRequest;

import java.time.LocalDateTime;
import java.util.List;

public record HeldCartResponse(
        Long id,
        String label,
        Long customerId,
        List<SaleRequest.SaleLineRequest> items,
        LocalDateTime updatedAt
) { }
