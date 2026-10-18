package com.arzuro.pos.sale.repository;

import com.arzuro.pos.sale.entity.SalePayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalePaymentRepository
        extends JpaRepository<SalePayment, Long> {

    List<SalePayment> findBySaleIdOrderByPaidAtDesc(Long saleId);
}