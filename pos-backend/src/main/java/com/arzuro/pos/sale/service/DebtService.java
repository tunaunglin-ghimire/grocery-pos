package com.arzuro.pos.sale.service;

import com.arzuro.pos.audit.service.AuditService;
import com.arzuro.pos.common.enums.PaymentMethod;
import com.arzuro.pos.common.enums.PaymentStatus;
import com.arzuro.pos.sale.dto.PaymentResponse;
import com.arzuro.pos.sale.dto.RepaymentRequest;
import com.arzuro.pos.sale.entity.Sale;
import com.arzuro.pos.sale.entity.SalePayment;
import com.arzuro.pos.sale.repository.SalePaymentRepository;
import com.arzuro.pos.sale.repository.SaleRepository;
import com.arzuro.pos.user.entity.User;
import com.arzuro.pos.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DebtService {

    private final SaleRepository saleRepository;
    private final SalePaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public DebtService(
            SaleRepository saleRepository,
            SalePaymentRepository paymentRepository,
            UserRepository userRepository,
            AuditService auditService
    ) {
        this.saleRepository = saleRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Transactional
    public PaymentResponse recordRepayment(
            Long saleId,
            RepaymentRequest request,
            String username
    ) {
        User cashier = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated cashier not found"
                ));

        Sale sale = saleRepository.findByIdForUpdate(saleId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sale not found"
                ));

        if (sale.getCustomer() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This sale is not associated with a customer"
            );
        }

        if (request.paymentMethod() != PaymentMethod.CASH
                && request.paymentMethod() != PaymentMethod.KBZPAY) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Repayment method must be CASH or KBZPAY"
            );
        }

        BigDecimal amount = request.amount();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Repayment amount must be greater than zero"
            );
        }

        if (amount.compareTo(sale.getAmountDue()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Repayment exceeds the outstanding balance"
            );
        }

        SalePayment payment = new SalePayment();
        payment.setSale(sale);
        payment.setReceivedBy(cashier);
        payment.setAmount(amount);
        payment.setPaymentMethod(request.paymentMethod());
        payment.setNote(
                request.note() == null || request.note().isBlank()
                        ? null
                        : request.note().trim()
        );

        paymentRepository.save(payment);

        BigDecimal newAmountPaid =
                sale.getAmountPaid().add(amount);

        BigDecimal newAmountDue =
                sale.getAmountDue().subtract(amount);

        sale.setAmountPaid(newAmountPaid);
        sale.setAmountDue(newAmountDue);

        sale.setPaymentStatus(
                newAmountDue.signum() == 0
                        ? PaymentStatus.PAID
                        : PaymentStatus.PARTIALLY_PAID
        );

        saleRepository.save(sale);
        auditService.record(username, "DEBT_REPAYMENT_RECORDED", sale.getReceiptNumber(),
                "Amount=" + amount.toPlainString() + "; method=" + request.paymentMethod()
                        + "; remainingDue=" + newAmountDue.toPlainString(), "payment");

        return new PaymentResponse(
                payment.getId(),
                sale.getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                cashier.getUserName(),
                payment.getPaidAt(),
                payment.getNote()
        );
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentHistory(Long saleId) {
        if (!saleRepository.existsById(saleId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Sale not found"
            );
        }

        return paymentRepository
                .findBySaleIdOrderByPaidAtDesc(saleId)
                .stream()
                .map(payment -> new PaymentResponse(
                        payment.getId(),
                        payment.getSale().getId(),
                        payment.getAmount(),
                        payment.getPaymentMethod(),
                        payment.getReceivedBy().getUserName(),
                        payment.getPaidAt(),
                        payment.getNote()
                ))
                .toList();
    }
}