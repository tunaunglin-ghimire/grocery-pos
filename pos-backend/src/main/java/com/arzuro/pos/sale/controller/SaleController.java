package com.arzuro.pos.sale.controller;

import com.arzuro.pos.common.enums.PaymentMethod;
import com.arzuro.pos.common.enums.PaymentStatus;
import com.arzuro.pos.sale.dto.SaleHistoryResponse;
import com.arzuro.pos.sale.dto.SaleRequest;
import com.arzuro.pos.sale.dto.SaleResponse;
import com.arzuro.pos.sale.service.SaleService;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    /*
    *   POST /api/sales/{id}/cancel
    *   GET /api/sales/{id}/receipt
    *   Idempotency key on sale creation to prevent duplicate sales when a terminal retries after a timeout.
    *   Refund/return endpoints with line-level quantities and stock/cash reversal rules.
     */

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse createSale(
            @Valid @RequestBody SaleRequest request,
            Authentication authentication
    ) {
        return saleService.createSale(
                request,
                authentication.getName()
        );
    }
    @GetMapping
    public SaleHistoryResponse getSalesHistory(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,

            @RequestParam(required = false)
            String cashier,

            @RequestParam(required = false)
            PaymentMethod paymentMethod,

            @RequestParam(required = false)
            PaymentStatus paymentStatus,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {
        return saleService.getSalesHistory(
                from,
                to,
                cashier,
                paymentMethod,
                paymentStatus,
                page,
                size
        );
    }

    @GetMapping("/{id}")
    public SaleResponse getSaleById(@PathVariable Long id) {
        return saleService.getSaleById(id);
    }

    @GetMapping("/receipt/{receiptNumber}")
    public SaleResponse getSaleByReceiptNumber(
            @PathVariable String receiptNumber
    ) {
        return saleService.getSaleByReceiptNumber(receiptNumber);
    }
}