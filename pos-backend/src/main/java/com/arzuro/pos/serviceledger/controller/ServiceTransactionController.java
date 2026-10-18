
package com.arzuro.pos.serviceledger.controller;

import com.arzuro.pos.serviceledger.dto.CreateServiceTransactionRequest;
import com.arzuro.pos.serviceledger.dto.ServiceTransactionResponse;
import com.arzuro.pos.serviceledger.service.ServiceTransactionService;

import org.springframework.http.HttpStatus;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/service-transactions")
public class ServiceTransactionController {

    private final ServiceTransactionService serviceTransactionService;

    public ServiceTransactionController(
            ServiceTransactionService serviceTransactionService
    ) {
        this.serviceTransactionService = serviceTransactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceTransactionResponse createTransaction(
          @Valid  @RequestBody CreateServiceTransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return serviceTransactionService.createTransaction(
                request,
                userDetails.getUsername()
        );
    }

    @GetMapping
    public java.util.List<ServiceTransactionResponse> getTransactions() {
        return serviceTransactionService.getTransactions();
    }

}
