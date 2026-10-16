package com.arzuro.pos.product.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        String barcode,
        String category,
        BigDecimal costPrice,
        BigDecimal sellingPrice,
        BigDecimal stockQuantity,
        String imageUrl,
        LocalDateTime createdAt
)
{
}
