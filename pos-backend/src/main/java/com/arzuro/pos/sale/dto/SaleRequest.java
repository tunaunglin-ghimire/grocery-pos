package com.arzuro.pos.sale.dto;

import com.arzuro.pos.common.enums.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record SaleRequest(

        @NotEmpty(message = "A sale must contain at least one item")
        @Size(max = 100, message = "A sale cannot contain more than 100 item lines")
        List<@NotNull @Valid SaleLineRequest> items,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @NotNull(message = "Discount amount is required")
        @DecimalMin(value = "0.00", message = "Discount must have at most 2 decimal places")
        BigDecimal discountAmount,

        @Positive(message = "Customer ID must be positive")
        Long customerId,

        @DecimalMin(value = "0.00", message = "Cash received cannot be negative")
        @Digits(integer = 12,fraction = 2, message = "Cash received must have at most 2 decimal places")
        BigDecimal cashReceived

) {
    public record SaleLineRequest(

            @NotNull(message = "Product ID is required")
            @Positive(message = "Product ID must be positive")
            Long productId,

            @NotNull(message = "Quantity is required")
            @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
            @Digits(integer = 9, fraction = 3, message = "Quantity may have at most 3 decimal places")
            BigDecimal quantity

    ) {}
}