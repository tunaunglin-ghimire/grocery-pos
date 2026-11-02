package com.arzuro.pos.customer.service;

import com.arzuro.pos.audit.service.AuditService;
import com.arzuro.pos.customer.dto.CustomerRequest;
import com.arzuro.pos.customer.dto.CustomerResponse;
import com.arzuro.pos.customer.entity.Customer;
import com.arzuro.pos.customer.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AuditService auditService;

    public CustomerService(CustomerRepository customerRepository, AuditService auditService) {
        this.customerRepository = customerRepository;
        this.auditService = auditService;
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request,String actor) {
        Customer customer = new Customer();
        applyRequest(customer, request);
        Customer saved = customerRepository.saveAndFlush(customer);
        auditService.record(actor, "CUSTOMER_CREATED", "Customer " + saved.getId(),
                "Credit limit=" + saved.getCreditLimit(), "customer");
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll(String search) {
        List<Customer> customers;

        if (search == null || search.isBlank()) {
            customers = customerRepository.findAllByOrderByNameAsc();
        } else {
            String term = search.trim();
            customers = customerRepository
                    .findByNameContainingIgnoreCaseOrPhoneNumberContaining(
                            term, term
                    );
        }

        return customers.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"
                ));

        return toResponse(customer);
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request,String actor) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"
                ));

        java.math.BigDecimal oldCreditLimit = customer.getCreditLimit();
        applyRequest(customer, request);
        Customer saved = customerRepository.saveAndFlush(customer);
        if (!java.util.Objects.equals(oldCreditLimit, saved.getCreditLimit())) {
            auditService.record(actor, "CUSTOMER_CREDIT_LIMIT_CHANGED", "Customer " + id,
                    "Old limit=" + oldCreditLimit + "; new limit=" + saved.getCreditLimit(), "customer");
        } else {
            auditService.record(actor, "CUSTOMER_UPDATED", "Customer " + id,
                    "Customer profile updated", "customer");
        }
        return toResponse(saved);
    }

    private void applyRequest(
            Customer customer,
            CustomerRequest request
    ) {
        customer.setName(request.name().trim());
        customer.setPhoneNumber(normalize(request.phoneNumber()));
        customer.setAddress(normalize(request.address()));
        customer.setNotes(normalize(request.notes()));
        // Preserve an existing limit when an older frontend omits the new field.
        if (request.creditLimit() != null) {
            customer.setCreditLimit(request.creditLimit());
        }
    }

    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getNotes(),
                customer.getCreditLimit(),
                customer.getCreatedAt()
        );
    }
}