
package com.arzuro.pos.serviceledger.entity;

import com.arzuro.pos.cashshift.entity.CashShift;
import com.arzuro.pos.common.enums.ServiceTransactionStatus;
import com.arzuro.pos.common.enums.ServiceTransactionType;
import com.arzuro.pos.common.enums.TransferDirection;
import com.arzuro.pos.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "service_transactions",
        indexes = {
                @Index(name = "idx_service_tx_created_at", columnList = "created_at"),
                @Index(name = "idx_service_tx_type", columnList = "transaction_type"),
                @Index(name = "idx_service_tx_reference", columnList = "external_reference")
        }
)
@Setter
@Getter
public class ServiceTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private ServiceTransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ServiceTransactionStatus status = ServiceTransactionStatus.COMPLETED;

    @Column(name = "principal_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal principalAmount;

    @Column(name = "service_fee", nullable = false, precision = 14, scale = 2)
    private BigDecimal serviceFee;

    @Column(name = "customer_cash_received", nullable = false, precision = 14, scale = 2)
    private BigDecimal customerCashReceived = BigDecimal.ZERO;

    @Column(name = "customer_cash_paid_out", nullable = false, precision = 14, scale = 2)
    private BigDecimal customerCashPaidOut = BigDecimal.ZERO;

    @Column(name = "wallet_balance_change", nullable = false, precision = 14, scale = 2)
    private BigDecimal walletBalanceChange = BigDecimal.ZERO;

    @Column(name = "service_cash_balance_change", nullable = false, precision = 14, scale = 2)
    private BigDecimal serviceCashBalanceChange = BigDecimal.ZERO;

    @Column(name = "fee_collected_in_cash", nullable = false, precision = 14, scale = 2)
    private BigDecimal feeCollectedInCash = BigDecimal.ZERO;

    @Column(name = "fee_collected_in_wallet", nullable = false, precision = 14, scale = 2)
    private BigDecimal feeCollectedInWallet = BigDecimal.ZERO;

    @Column(name = "external_reference", length = 100)
    private String externalReference;

    @Column(length = 500)
    private String note;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "performed_by_id", nullable = false)
    private User performedBy;

    @Enumerated(EnumType.STRING)
    private TransferDirection transferDirection;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cash_shift_id", nullable = false)
    private CashShift cashShift;

    private BigDecimal cashOutFromServiceCash = BigDecimal.ZERO;
    private BigDecimal cashOutFromDrawer = BigDecimal.ZERO;

    private BigDecimal walletBalanceAfter;
    private BigDecimal serviceCashBalanceAfter;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = ServiceTransactionStatus.COMPLETED;
        }
        if (principalAmount == null) {
            principalAmount = BigDecimal.ZERO;
        }
        if (serviceFee == null) {
            serviceFee = BigDecimal.ZERO;
        }
        if (customerCashReceived == null) {
            customerCashReceived = BigDecimal.ZERO;
        }
        if (customerCashPaidOut == null) {
            customerCashPaidOut = BigDecimal.ZERO;
        }
        if (walletBalanceChange == null) {
            walletBalanceChange = BigDecimal.ZERO;
        }
        if (serviceCashBalanceChange == null) {
            serviceCashBalanceChange = BigDecimal.ZERO;
        }
        if (feeCollectedInCash == null) {
            feeCollectedInCash = BigDecimal.ZERO;
        }
        if (feeCollectedInWallet == null) {
            feeCollectedInWallet = BigDecimal.ZERO;
        }
    }

}
