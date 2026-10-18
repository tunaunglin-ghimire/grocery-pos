package com.arzuro.pos.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record StockAdjustmentRequest(
        @NotNull @Positive Long productId,
        @NotNull BigDecimal quantityChange,
        @NotNull AdjustmentReason reason,
        String note
) {
    public enum AdjustmentReason {
        STOCK_COUNT_CORRECTION,
        OPENING_STOCK,
        OTHER
    }
}