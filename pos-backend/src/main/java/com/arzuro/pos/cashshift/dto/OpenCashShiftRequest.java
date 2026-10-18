package com.arzuro.pos.cashshift.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class OpenCashShiftRequest {

    @NotNull(message = "Opening cash is required")
    @DecimalMin(value = "0.00", message = "Opening cash cannot be negative")
    private BigDecimal openingCash;

    @Size(max = 500, message = "Opening note cannot exceed 500 characters")
    private String openingNote;

    public BigDecimal getOpeningCash() {
        return openingCash;
    }

    public void setOpeningCash(BigDecimal openingCash) {
        this.openingCash = openingCash;
    }

    public String getOpeningNote() {
        return openingNote;
    }

    public void setOpeningNote(String openingNote) {
        this.openingNote = openingNote;
    }
}