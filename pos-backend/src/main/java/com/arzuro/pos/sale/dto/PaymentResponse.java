package com.arzuro.pos.sale.dto;

import com.arzuro.pos.common.enums.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long saleId,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String receivedBy,
        LocalDateTime paidAt,
        String note
) {}