
package com.arzuro.pos.dashboard.dto;

import java.math.BigDecimal;

public record InventoryDashboardResponse(
        long totalProducts,
        long productsInStock,
        long lowStockProducts,
        long outOfStockProducts,
        BigDecimal totalUnitsInStock,
        BigDecimal totalInventoryCostValue
) {}
