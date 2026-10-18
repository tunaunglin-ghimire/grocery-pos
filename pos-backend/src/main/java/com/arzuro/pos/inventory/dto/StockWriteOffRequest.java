package com.arzuro.pos.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record StockWriteOffRequest(
        @NotNull @Positive Long productId,
        @NotNull @Positive BigDecimal quantity,
        @NotNull WriteOffReason reason,
        String note
) {
    public enum WriteOffReason {
        DAMAGE,
        EXPIRY
    }
}