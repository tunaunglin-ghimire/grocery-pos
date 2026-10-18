package com.arzuro.pos.serviceledger.service;

import com.arzuro.pos.common.enums.ServiceBalanceType;
import com.arzuro.pos.serviceledger.entity.ServiceAccount;
import com.arzuro.pos.serviceledger.repository.ServiceAccountRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import java.math.BigDecimal;

@Service
public class ServiceAccountService {

    private final ServiceAccountRepository serviceAccountRepository;

    public ServiceAccountService(
            ServiceAccountRepository serviceAccountRepository) {
        this.serviceAccountRepository = serviceAccountRepository;
    }

    @PostConstruct
    public void initializeAccounts() {
        initializeAccount(ServiceBalanceType.WALLET);
        initializeAccount(ServiceBalanceType.SERVICE_CASH);
    }

    @Transactional
    public void initializeAccount(ServiceBalanceType balanceType) {
        if (serviceAccountRepository.findByBalanceType(balanceType).isEmpty()) {
            ServiceAccount account = new ServiceAccount();
            account.setBalanceType(balanceType);
            account.setBalance(BigDecimal.ZERO);

            serviceAccountRepository.save(account);
        }
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public BigDecimal changeBalance(
            ServiceBalanceType balanceType,
            BigDecimal amountChange) {

        if (amountChange == null) {
            throw new IllegalArgumentException("Balance change cannot be null");
        }

        ServiceAccount account = serviceAccountRepository
                .findByBalanceTypeForUpdate(balanceType)
                .orElseThrow(() -> new IllegalStateException(
                        "Service account not initialized: " + balanceType));

        BigDecimal currentBalance = account.getBalance();
        BigDecimal newBalance = currentBalance.add(amountChange);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient " + balanceType + " balance");
        }

        account.setBalance(newBalance);
        serviceAccountRepository.save(account);

        return newBalance;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public BigDecimal withdrawAvailableServiceCash(BigDecimal requestedAmount) {
        if (requestedAmount == null
                || requestedAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Requested amount cannot be negative or null");
        }

        ServiceAccount account = serviceAccountRepository
                .findByBalanceTypeForUpdate(ServiceBalanceType.SERVICE_CASH)
                .orElseThrow(() -> new IllegalStateException(
                        "SERVICE_CASH account not initialized"));

        BigDecimal available = account.getBalance();

        BigDecimal amountToWithdraw = available.min(requestedAmount);

        account.setBalance(available.subtract(amountToWithdraw));
        serviceAccountRepository.save(account);

        return amountToWithdraw;
    }
    @Transactional
    public BigDecimal initializeOpeningWalletBalance(
            BigDecimal openingBalance) {

        if (openingBalance == null
                || openingBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Opening balance cannot be negative or null");
        }

        ServiceAccount account = serviceAccountRepository
                .findByBalanceTypeForUpdate(ServiceBalanceType.WALLET)
                .orElseThrow(() -> new IllegalStateException(
                        "WALLET account not initialized"));

        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException(
                    "Wallet already has a balance. Opening balance can only be initialized once.");
        }

        account.setBalance(openingBalance);
        serviceAccountRepository.save(account);

        return account.getBalance();
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(ServiceBalanceType balanceType) {
        return serviceAccountRepository.findByBalanceType(balanceType)
                .orElseThrow(() -> new IllegalStateException(
                        "Service account not initialized: " + balanceType))
                .getBalance();
    }
}