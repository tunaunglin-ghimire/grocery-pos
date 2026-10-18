package com.arzuro.pos.serviceledger.controller;

import com.arzuro.pos.common.enums.ServiceBalanceType;
import com.arzuro.pos.serviceledger.service.ServiceAccountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/service-accounts")
public class ServiceAccountController {

    private final ServiceAccountService serviceAccountService;

    public ServiceAccountController(
            ServiceAccountService serviceAccountService) {
        this.serviceAccountService = serviceAccountService;
    }

    @GetMapping("/balances")
    public Map<String, BigDecimal> getBalances() {
        return Map.of(
                "walletBalance",
                serviceAccountService.getBalance(ServiceBalanceType.WALLET),

                "serviceCashBalance",
                serviceAccountService.getBalance(ServiceBalanceType.SERVICE_CASH)
        );
    }
}