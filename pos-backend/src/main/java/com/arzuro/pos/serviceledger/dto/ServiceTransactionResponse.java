package com.arzuro.pos.serviceledger.dto;

import com.arzuro.pos.common.enums.ServiceTransactionStatus;
import com.arzuro.pos.common.enums.ServiceTransactionType;
import com.arzuro.pos.common.enums.TransferDirection;
import com.arzuro.pos.serviceledger.entity.ServiceTransaction;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Getter
public class ServiceTransactionResponse {

    private Long id;
    private Long cashShiftId;
    private ServiceTransactionType transactionType;
    private TransferDirection transferDirection;
    private ServiceTransactionStatus status;
    private BigDecimal principalAmount;
    private BigDecimal serviceFee;
    private BigDecimal customerCashReceived;
    private BigDecimal customerCashPaidOut;
    private BigDecimal walletBalanceChange;
    private BigDecimal serviceCashBalanceChange;
    private BigDecimal feeCollectedInCash;
    private BigDecimal feeCollectedInWallet;
    private String externalReference;
    private String note;
    private Integer performedById;
    private String performedByName;
    private BigDecimal walletBalanceAfter;
    private BigDecimal serviceCashBalanceAfter;
    private LocalDateTime createdAt;

    public static ServiceTransactionResponse from(
            ServiceTransaction transaction) {

        ServiceTransactionResponse response =
                new ServiceTransactionResponse();

        response.id = transaction.getId();
        response.cashShiftId = transaction.getCashShift().getId();
        response.transactionType = transaction.getTransactionType();
        response.status = transaction.getStatus();
        response.principalAmount = transaction.getPrincipalAmount();
        response.serviceFee = transaction.getServiceFee();
        response.customerCashReceived = transaction.getCustomerCashReceived();
        response.customerCashPaidOut = transaction.getCustomerCashPaidOut();
        response.walletBalanceChange = transaction.getWalletBalanceChange();
        response.serviceCashBalanceChange =
                transaction.getServiceCashBalanceChange();
        response.feeCollectedInCash = transaction.getFeeCollectedInCash();
        response.feeCollectedInWallet = transaction.getFeeCollectedInWallet();
        response.externalReference = transaction.getExternalReference();
        response.note = transaction.getNote();
        response.performedById = transaction.getPerformedBy().getId();
        response.performedByName = transaction.getPerformedBy().getName();
        response.walletBalanceAfter = transaction.getWalletBalanceAfter();
        response.serviceCashBalanceAfter =
                transaction.getServiceCashBalanceAfter();
        response.createdAt = transaction.getCreatedAt();
        response.transferDirection = transaction.getTransferDirection();


        return response;
    }

}