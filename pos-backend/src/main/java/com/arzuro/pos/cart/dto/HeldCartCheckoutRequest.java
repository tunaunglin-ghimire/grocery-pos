package com.arzuro.pos.cart.dto;

import com.arzuro.pos.common.enums.PaymentMethod;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record HeldCartCheckoutRequest(
        @NotNull PaymentMethod paymentMethod,
        @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal discountAmount,
        @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal cashReceived
) { }
