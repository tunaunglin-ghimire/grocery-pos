package com.arzuro.pos.cashshift.dto;

import com.arzuro.pos.cashshift.entity.CashShift;
import com.arzuro.pos.common.enums.CashShiftStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CashShiftResponse {

    private Long id;
    private Integer cashierId;
    private String cashierName;
    private CashShiftStatus status;
    private BigDecimal openingCash;
    private BigDecimal expectedClosingCash;
    private BigDecimal actualClosingCash;
    private BigDecimal cashDifference;
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;
    private String openingNote;
    private String closingNote;

    public static CashShiftResponse from(CashShift shift) {
        CashShiftResponse response = new CashShiftResponse();

        response.id = shift.getId();
        response.cashierId = shift.getCashier().getId();
        response.cashierName = shift.getCashier().getName();
        response.status = shift.getStatus();
        response.openingCash = shift.getOpeningCash();
        response.expectedClosingCash = shift.getExpectedClosingCash();
        response.actualClosingCash = shift.getActualClosingCash();
        response.cashDifference = shift.getCashDifference();
        response.openedAt = shift.getOpenedAt();
        response.closedAt = shift.getClosedAt();
        response.openingNote = shift.getOpeningNote();
        response.closingNote = shift.getClosingNote();

        return response;
    }

    public Long getId() { return id; }
    public Integer getCashierId() { return cashierId; }
    public String getCashierName() { return cashierName; }
    public CashShiftStatus getStatus() { return status; }
    public BigDecimal getOpeningCash() { return openingCash; }
    public BigDecimal getExpectedClosingCash() { return expectedClosingCash; }
    public BigDecimal getActualClosingCash() { return actualClosingCash; }
    public BigDecimal getCashDifference() { return cashDifference; }
    public LocalDateTime getOpenedAt() { return openedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public String getOpeningNote() { return openingNote; }
    public String getClosingNote() { return closingNote; }
}
