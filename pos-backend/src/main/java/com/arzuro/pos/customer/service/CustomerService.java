package com.arzuro.pos.customer.service;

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

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        Customer customer = new Customer();
        applyRequest(customer, request);

        return toResponse(customerRepository.save(customer));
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
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"
                ));

        applyRequest(customer, request);

        return toResponse(customerRepository.save(customer));
    }

    private void applyRequest(
            Customer customer,
            CustomerRequest request
    ) {
        customer.setName(request.name().trim());
        customer.setPhoneNumber(normalize(request.phoneNumber()));
        customer.setAddress(normalize(request.address()));
        customer.setNotes(normalize(request.notes()));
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
                customer.getCreatedAt()
        );
    }
}