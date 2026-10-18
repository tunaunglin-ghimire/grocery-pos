
package com.arzuro.pos.cashshift.dto;

import com.arzuro.pos.cashshift.entity.CashMovement;
import com.arzuro.pos.common.enums.CashMovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CashMovementResponse {

    private Long id;
    private Long cashShiftId;
    private CashMovementType movementType;
    private BigDecimal amount;
    private String note;
    private Integer recordedById;
    private String recordedByName;
    private String referenceType;
    private Long referenceId;
    private LocalDateTime createdAt;

    public static CashMovementResponse from(CashMovement movement) {
        CashMovementResponse response = new CashMovementResponse();

        response.id = movement.getId();
        response.cashShiftId = movement.getCashShift().getId();
        response.movementType = movement.getMovementType();
        response.amount = movement.getAmount();
        response.note = movement.getNote();
        response.recordedById = movement.getRecordedBy().getId();
        response.recordedByName = movement.getRecordedBy().getName();
        response.referenceType = movement.getReferenceType();
        response.referenceId = movement.getReferenceId();
        response.createdAt = movement.getCreatedAt();

        return response;
    }

    public Long getId() { return id; }
    public Long getCashShiftId() { return cashShiftId; }
    public CashMovementType getMovementType() { return movementType; }
    public BigDecimal getAmount() { return amount; }
    public String getNote() { return note; }
    public Integer getRecordedById() { return recordedById; }
    public String getRecordedByName() { return recordedByName; }
    public String getReferenceType() { return referenceType; }
    public Long getReferenceId() { return referenceId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
