package com.arzuro.pos.serviceledger.dto;

import com.arzuro.pos.common.enums.ServiceFeePaymentMethod;
import com.arzuro.pos.common.enums.ServiceTransactionType;
import com.arzuro.pos.common.enums.TransferDirection;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CreateServiceTransactionRequest {

    @NotNull(message = "Transaction type is required")
    private ServiceTransactionType transactionType;

    // Required for TRANSFER; ignored for CASH_IN and CASH_OUT.
    private TransferDirection transferDirection;

    @NotNull(message = "Principal amount is required")
    @DecimalMin(value = "0.01", message = "Principal must be greater than zero")
    private BigDecimal principalAmount;

    @NotNull(message = "Service fee is required")
    @DecimalMin(value = "0.00", message = "Service fee cannot be negative")
    private BigDecimal serviceFee;

    @NotNull(message = "Fee payment method is required")
    private ServiceFeePaymentMethod feePaymentMethod;

    @Size(max = 100, message = "External reference cannot exceed 100 characters")
    private String externalReference;

    @Size(max = 500, message = "Note cannot exceed 500 characters")
    private String note;

    public ServiceTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(ServiceTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public TransferDirection getTransferDirection() {
        return transferDirection;
    }

    public void setTransferDirection(TransferDirection transferDirection) {
        this.transferDirection = transferDirection;
    }

    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }

    public void setPrincipalAmount(BigDecimal principalAmount) {
        this.principalAmount = principalAmount;
    }

    public BigDecimal getServiceFee() {
        return serviceFee;
    }

    public void setServiceFee(BigDecimal serviceFee) {
        this.serviceFee = serviceFee;
    }

    public ServiceFeePaymentMethod getFeePaymentMethod() {
        return feePaymentMethod;
    }

    public void setFeePaymentMethod(ServiceFeePaymentMethod feePaymentMethod) {
        this.feePaymentMethod = feePaymentMethod;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(String externalReference) {
        this.externalReference = externalReference;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}