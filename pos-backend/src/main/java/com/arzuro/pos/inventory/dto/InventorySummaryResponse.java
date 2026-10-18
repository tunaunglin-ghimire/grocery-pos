package com.arzuro.pos.inventory.dto;

import java.math.BigDecimal;

public record InventorySummaryResponse(
        long totalProducts,
        long productsInStock,
        long lowStockProducts,
        long outOfStockProducts,
        BigDecimal totalUnitsInStock,
        BigDecimal totalInventoryCostValue
) {}