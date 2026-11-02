package com.arzuro.pos.sale.dto;

import com.arzuro.pos.common.enums.PaymentMethod;
import com.arzuro.pos.common.enums.PaymentStatus;
import com.arzuro.pos.common.enums.SaleStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(
        Long id,
        String receiptNumber,
        String cashierUsername,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal totalAmount,
        BigDecimal totalCost,
        BigDecimal grossProfit,
        PaymentMethod paymentMethod,
        SaleStatus status,
        LocalDateTime createdAt,
        List<SaleItemResponse> items,
        Long customerId,
        String customerName,
        BigDecimal amountPaid,
        BigDecimal amountDue,
        PaymentStatus paymentStatus,
        BigDecimal changeGiven
) {
    public record SaleItemResponse(
            Long productId,
            String productName,
            BigDecimal quantity,
            BigDecimal unitSellingPrice,
            BigDecimal unitCostPrice,
            BigDecimal lineTotal,
            BigDecimal lineCost,
            BigDecimal lineProfit
    ) {}
}