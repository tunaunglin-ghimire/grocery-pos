package com.arzuro.pos.customer.repository;

import com.arzuro.pos.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    List<Customer> findAllByOrderByNameAsc();

    List<Customer> findByNameContainingIgnoreCaseOrPhoneNumberContaining(
            String name,
            String phoneNumber
    );
}