package com.arzuro.pos.inventory.dto;

import com.arzuro.pos.common.enums.StockMovementType;
import com.arzuro.pos.inventory.entity.StockMovement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockMovementResponse(
        Long id,
        Long productId,
        String productName,
        String barcode,
        StockMovementType movementType,
        BigDecimal quantityChange,
        BigDecimal quantityBefore,
        BigDecimal quantityAfter,
        BigDecimal unitCost,
        String performedBy,
        Long saleId,
        String receiptNumber,
        String note,
        LocalDateTime createdAt
) {
    public static StockMovementResponse from(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getProduct().getName(),
                movement.getProduct().getBarcode(),
                movement.getMovementType(),
                movement.getQuantityChange(),
                movement.getQuantityBefore(),
                movement.getQuantityAfter(),
                movement.getUnitCost(),
                movement.getPerformedBy().getUserName(),
                movement.getSale() != null
                        ? movement.getSale().getId() : null,
                movement.getSale() != null
                        ? movement.getSale().getReceiptNumber() : null,
                movement.getNote(),
                movement.getCreatedAt()
        );
    }
}