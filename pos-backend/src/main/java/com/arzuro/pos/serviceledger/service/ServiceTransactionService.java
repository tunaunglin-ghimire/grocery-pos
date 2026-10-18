
package com.arzuro.pos.serviceledger.service;

import com.arzuro.pos.cashshift.entity.CashMovement;
import com.arzuro.pos.cashshift.entity.CashShift;
import com.arzuro.pos.cashshift.repository.CashMovementRepository;
import com.arzuro.pos.cashshift.repository.CashShiftRepository;
import com.arzuro.pos.common.enums.*;
import com.arzuro.pos.serviceledger.dto.CreateServiceTransactionRequest;
import com.arzuro.pos.serviceledger.dto.ServiceTransactionResponse;
import com.arzuro.pos.serviceledger.entity.ServiceTransaction;
import com.arzuro.pos.serviceledger.repository.ServiceTransactionRepository;
import com.arzuro.pos.user.entity.User;
import com.arzuro.pos.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class ServiceTransactionService {

    private final ServiceTransactionRepository transactionRepository;
    private final ServiceAccountService accountService;
    private final CashShiftRepository cashShiftRepository;
    private final CashMovementRepository cashMovementRepository;
    private final UserRepository userRepository;

    public ServiceTransactionService(
            ServiceTransactionRepository transactionRepository,
            ServiceAccountService accountService,
            CashShiftRepository cashShiftRepository,
            CashMovementRepository cashMovementRepository,
            UserRepository userRepository
    ) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
        this.cashShiftRepository = cashShiftRepository;
        this.cashMovementRepository = cashMovementRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ServiceTransactionResponse createTransaction(
            CreateServiceTransactionRequest request,
            String username
    ) {
        User cashier = userRepository.findByUserName(username)
                .orElseThrow(() ->
                        new EntityNotFoundException("Cashier not found"));

        CashShift shift = cashShiftRepository
                .findFirstByCashier_IdAndStatusOrderByOpenedAtDesc(
                        cashier.getId(),
                        CashShiftStatus.OPEN
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Open a cash shift before recording service transactions"
                        ));
        if (request.getTransactionType() == ServiceTransactionType.TRANSFER
                && request.getTransferDirection() == null) {
            throw new IllegalArgumentException(
                    "Transfer direction is required for transfers"
            );
        }

        BigDecimal principal = money(request.getPrincipalAmount());
        BigDecimal fee = money(request.getServiceFee());

        if (principal.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Principal amount must be greater than zero");
        }

        if (fee.signum() < 0) {
            throw new IllegalArgumentException(
                    "Service fee cannot be negative");
        }

        if (request.getTransactionType() == null) {
            throw new IllegalArgumentException(
                    "Transaction type is required");
        }

        if (request.getFeePaymentMethod() == null) {
            throw new IllegalArgumentException(
                    "Fee payment method is required");
        }

        if (request.getTransactionType() == ServiceTransactionType.TRANSFER
                && request.getTransferDirection() == null) {
            throw new IllegalArgumentException(
                    "Transfer direction is required for transfers");
        }

        /*
         * Lock/update accounts in a consistent order:
         * WALLET first, SERVICE_CASH second.
         *
         * These operations must execute inside this transaction.
         */
// Lock accounts in the same order for every service transaction.
// A zero balance change obtains the write lock without changing the balance.
        accountService.changeBalance(
                ServiceBalanceType.WALLET,
                BigDecimal.ZERO
        );

        BigDecimal walletBefore =
                accountService.getBalance(ServiceBalanceType.WALLET);

        BigDecimal serviceCashBefore =
                accountService.changeBalance(
                        ServiceBalanceType.SERVICE_CASH,
                        BigDecimal.ZERO
                );

        BigDecimal walletPrincipalChange =
                calculateWalletPrincipalChange(
                        request.getTransactionType(),
                        request.getTransferDirection(),
                        principal
                );

        BigDecimal walletFeeChange =
                request.getFeePaymentMethod()
                        == ServiceFeePaymentMethod.WALLET
                        ? fee
                        : BigDecimal.ZERO;

        BigDecimal walletChange =
                walletPrincipalChange.add(walletFeeChange);

        /*
         * A wallet-paid fee is separate service-fee income.
         * The principal is never counted as revenue.
         */
        BigDecimal walletAfter = accountService.changeBalance(
                ServiceBalanceType.WALLET,
                walletChange
        );

        BigDecimal cashInDrawer;
        BigDecimal cashOutOfDrawer;

        switch (request.getTransactionType()) {
            case CASH_IN -> {
                cashInDrawer = principal;
                cashOutOfDrawer = BigDecimal.ZERO;
            }

            case CASH_OUT -> {
                cashInDrawer = BigDecimal.ZERO;
                cashOutOfDrawer = principal;
            }

            case TRANSFER -> {
                if (request.getTransferDirection()
                        == TransferDirection.OUTGOING) {
                    cashInDrawer = principal;
                    cashOutOfDrawer = BigDecimal.ZERO;
                } else {
                    cashInDrawer = BigDecimal.ZERO;
                    cashOutOfDrawer = principal;
                }
            }

            default -> throw new IllegalArgumentException(
                    "Unsupported service transaction type");
        }

        BigDecimal feeInCash =
                request.getFeePaymentMethod()
                        == ServiceFeePaymentMethod.CASH
                        ? fee
                        : BigDecimal.ZERO;

        BigDecimal cashOutFromServiceCash = BigDecimal.ZERO;
        BigDecimal cashOutFromDrawer = cashOutOfDrawer;

        if (request.getTransactionType()
                == ServiceTransactionType.CASH_OUT) {

            /*
             * SERVICE_CASH is an allocation within the drawer,
             * not extra physical cash. Its use does not change
             * the total drawer outflow.
             */
            cashOutFromServiceCash =
                    accountService.withdrawAvailableServiceCash(principal);

            cashOutFromDrawer =
                    principal.subtract(cashOutFromServiceCash);
        }




// Only physical cash affects the drawer total.
        BigDecimal netDrawerChange =
                cashInDrawer
                        .add(feeInCash)
                        .subtract(cashOutOfDrawer);

        shift.setExpectedClosingCash(
                money(shift.getExpectedClosingCash())
                        .add(netDrawerChange)
        );

        cashShiftRepository.save(shift);

        BigDecimal serviceCashAfter =
                accountService.getBalance(ServiceBalanceType.SERVICE_CASH);

        ServiceTransaction transaction = new ServiceTransaction();

        transaction.setTransactionType(request.getTransactionType());
        transaction.setTransferDirection(request.getTransferDirection());
        transaction.setPrincipalAmount(principal);
        transaction.setServiceFee(fee);
        transaction.setFeeCollectedInCash(feeInCash);
        transaction.setFeeCollectedInWallet(
                request.getFeePaymentMethod()
                        == ServiceFeePaymentMethod.WALLET
                        ? fee
                        : BigDecimal.ZERO
        );

        transaction.setCustomerCashReceived(cashInDrawer);
        transaction.setCustomerCashPaidOut(cashOutOfDrawer);
        transaction.setWalletBalanceChange(walletChange);
        transaction.setServiceCashBalanceChange(
                serviceCashAfter.subtract(serviceCashBefore)
        );
        transaction.setCashOutFromServiceCash(cashOutFromServiceCash);
        transaction.setCashOutFromDrawer(cashOutFromDrawer);
        transaction.setWalletBalanceAfter(walletAfter);
        transaction.setServiceCashBalanceAfter(serviceCashAfter);
        transaction.setExternalReference(request.getExternalReference());
        transaction.setNote(request.getNote());
        transaction.setPerformedBy(cashier);
        transaction.setCashShift(shift);
        transaction.setCreatedAt(LocalDateTime.now());
        ServiceTransaction saved = transactionRepository.saveAndFlush(transaction);

        /*
         * CashMovement amounts are positive.
         * Movement type determines the direction.
         */
// Record the principal receipt separately from the fee.
        if (cashInDrawer.signum() > 0) {
            saveCashMovement(
                    shift,
                    cashier,
                    getCashInMovementType(
                            request.getTransactionType(),
                            request.getTransferDirection()
                    ),
                    cashInDrawer,
                    "Service transaction principal received",
                    saved
            );
        }

        if (cashOutOfDrawer.signum() > 0) {
            saveCashMovement(
                    shift,
                    cashier,
                    CashMovementType.SERVICE_CASH_OUT,
                    cashOutOfDrawer,
                    "Service transaction principal paid out",
                    saved
            );
        }

// Record the fee exactly once.
        if (feeInCash.signum() > 0) {
            saveCashMovement(
                    shift,
                    cashier,
                    CashMovementType.SERVICE_FEE_RECEIVED,
                    feeInCash,
                    "Service fee received in cash",
                    saved
            );
        }

        return ServiceTransactionResponse.from(saved);
    }


    @Transactional(readOnly = true)
    public java.util.List<ServiceTransactionResponse> getTransactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(ServiceTransactionResponse::from)
                .toList();
    }


    private BigDecimal calculateWalletPrincipalChange(
            ServiceTransactionType type,
            TransferDirection direction,
            BigDecimal principal
    ) {
        return switch (type) {
            case CASH_IN -> principal.negate();
            case CASH_OUT -> principal;
            case TRANSFER -> {
                if (direction == TransferDirection.OUTGOING) {
                    yield principal.negate();
                }
                yield principal;
            }
        };
    }

    private CashMovementType getCashInMovementType(
            ServiceTransactionType type,
            TransferDirection direction
    ) {
        return switch (type) {
            case CASH_IN -> CashMovementType.SERVICE_CASH_IN;
            case CASH_OUT -> CashMovementType.SERVICE_CASH_OUT;
            case TRANSFER -> direction == TransferDirection.OUTGOING
                    ? CashMovementType.SERVICE_CASH_IN
                    : CashMovementType.SERVICE_CASH_OUT;
        };
    }

    private void saveCashMovement(
            CashShift shift,
            User cashier,
            CashMovementType movementType,
            BigDecimal amount,
            String note,
            ServiceTransaction transaction
    ) {
        CashMovement movement = new CashMovement();
        movement.setCashShift(shift);
        movement.setRecordedBy(cashier);
        movement.setMovementType(movementType);
        movement.setAmount(money(amount));
        movement.setNote(note);
        movement.setReferenceType("SERVICE_TRANSACTION");
        movement.setReferenceId(transaction.getId());

        cashMovementRepository.save(movement);
    }

    private BigDecimal money(BigDecimal amount) {
        if (amount == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY);
        }

        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }
}
