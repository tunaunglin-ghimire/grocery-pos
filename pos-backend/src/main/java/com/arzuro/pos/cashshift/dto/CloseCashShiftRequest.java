package com.arzuro.pos.cashshift.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CloseCashShiftRequest {

    @NotNull(message = "Actual closing cash is required")
    @DecimalMin(
            value = "0.00",
            message = "Actual closing cash cannot be negative"
    )
    private BigDecimal actualClosingCash;

    @Size(max = 500, message = "Closing note cannot exceed 500 characters")
    private String closingNote;

    public BigDecimal getActualClosingCash() {
        return actualClosingCash;
    }

    public void setActualClosingCash(BigDecimal actualClosingCash) {
        this.actualClosingCash = actualClosingCash;
    }

    public String getClosingNote() {
        return closingNote;
    }

    public void setClosingNote(String closingNote) {
        this.closingNote = closingNote;
    }
}