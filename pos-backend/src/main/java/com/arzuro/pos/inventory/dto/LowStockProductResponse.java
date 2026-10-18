package com.arzuro.pos.inventory.dto;

import com.arzuro.pos.product.entity.Product;
import java.math.BigDecimal;

public record LowStockProductResponse(
        Long productId,
        String name,
        String barcode,
        BigDecimal stockQuantity,
        BigDecimal minimumStockQuantity,
        String status
) {
    public static LowStockProductResponse from(Product product) {
        String status = product.getStockQuantity()
                .compareTo(BigDecimal.ZERO) <= 0
                ? "OUT_OF_STOCK"
                : "LOW_STOCK";

        return new LowStockProductResponse(
                product.getId(),
                product.getName(),
                product.getBarcode(),
                product.getStockQuantity(),
                product.getMinimumStockQuantity(),
                status
        );
    }
}