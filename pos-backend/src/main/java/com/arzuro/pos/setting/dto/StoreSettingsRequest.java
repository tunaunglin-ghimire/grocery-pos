package com.arzuro.pos.setting.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record StoreSettingsRequest(
        @NotBlank @Size(max = 100) String storeName,
        @Size(max = 30) String storePhone,
        @Size(max = 255) String storeAddress,
        @NotBlank @Pattern(regexp = "MMK|USD|THB") String currency,
        @Size(max = 250) String receiptFooter,
        boolean taxEnabled,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00")
        BigDecimal taxRate,
        @NotBlank @Pattern(regexp = "CASH|MOBILE_PAY|CARD")
        String defaultPayment,
        @Min(0) @Max(100000) int lowStockThreshold
) {}