package com.arzuro.pos.sale.dto;

import com.arzuro.pos.common.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record SaleRequest(

        @NotEmpty
        List<@Valid SaleLineRequest> items,

        @NotNull
        PaymentMethod paymentMethod,

        @NotNull
        @DecimalMin("0.00")
        BigDecimal discountAmount,

        @Positive
        Long customerId

) {
    public record SaleLineRequest(

            @NotNull
            @Positive
            Long productId,

            @NotNull
            @DecimalMin(value = "0.001")
            @Digits(integer = 9, fraction = 3)
            BigDecimal quantity

    ) {}
}