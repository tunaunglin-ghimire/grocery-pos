package com.arzuro.pos.sale.controller;

import com.arzuro.pos.sale.dto.PaymentResponse;
import com.arzuro.pos.sale.dto.RepaymentRequest;
import com.arzuro.pos.sale.service.DebtService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales/{saleId}/payments")
public class DebtController {

    private final DebtService debtService;

    public DebtController(DebtService debtService) {
        this.debtService = debtService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse recordRepayment(
            @PathVariable Long saleId,
            @Valid @RequestBody RepaymentRequest request,
            Authentication authentication
    ) {
        return debtService.recordRepayment(
                saleId,
                request,
                authentication.getName()
        );
    }

    @GetMapping
    public List<PaymentResponse> getPaymentHistory(
            @PathVariable Long saleId
    ) {
        return debtService.getPaymentHistory(saleId);
    }
}