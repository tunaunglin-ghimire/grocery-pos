package com.arzuro.pos.customer.controller;

import com.arzuro.pos.customer.dto.CustomerRequest;
import com.arzuro.pos.customer.dto.CustomerResponse;
import com.arzuro.pos.customer.service.CustomerService;
import com.arzuro.pos.sale.repository.SaleRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final SaleRepository saleRepository;

    public CustomerController(CustomerService customerService,SaleRepository saleRepository) {
        this.customerService = customerService;
        this.saleRepository = saleRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(
            @Valid @RequestBody CustomerRequest request,
            @Valid String actor
    ) {
        return customerService.create(request,actor);
    }

    @GetMapping
    public List<CustomerResponse> findAll(
            @RequestParam(required = false) String search
    ) {
        return customerService.findAll(search);
    }
    @GetMapping("/{id}/balance")
    public Map<String, Object> getCustomerBalance(
            @PathVariable Long id
    ) {
        CustomerResponse customer = customerService.findById(id);

        BigDecimal outstanding =
                saleRepository.getCustomerOutstandingBalance(id);

        return Map.of(
                "customerId", customer.id(),
                "customerName", customer.name(),
                "outstandingBalance", outstanding
        );
    }

    @GetMapping("/{id}")
    public CustomerResponse findById(@PathVariable Long id) {
        return customerService.findById(id);
    }

    @PutMapping("/{id}")
    public CustomerResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request,
            @Valid String actor
    ) {
        return customerService.update(id, request,actor);
    }
}