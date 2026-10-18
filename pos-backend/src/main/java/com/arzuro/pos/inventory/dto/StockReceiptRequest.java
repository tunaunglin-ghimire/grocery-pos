package com.arzuro.pos.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record StockReceiptRequest(
        @NotNull @Positive Long productId,
        @NotNull @Positive BigDecimal quantity,
        @NotNull @DecimalMin("0.00") BigDecimal unitCost,
        String note
) {}