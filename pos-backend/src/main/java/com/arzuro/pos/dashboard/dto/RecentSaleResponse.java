
package com.arzuro.pos.dashboard.dto;

import com.arzuro.pos.common.enums.PaymentMethod;
import com.arzuro.pos.common.enums.PaymentStatus;
import com.arzuro.pos.common.enums.SaleStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RecentSaleResponse(
        Long saleId,
        String receiptNumber,
        String cashierName,
        BigDecimal totalAmount,
        BigDecimal amountPaid,
        BigDecimal amountDue,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        SaleStatus status,
        LocalDateTime createdAt
) {}
