package com.arzuro.pos.sale.service;

import com.arzuro.pos.audit.service.AuditService;
import com.arzuro.pos.common.enums.PaymentMethod;
import com.arzuro.pos.common.enums.PaymentStatus;
import com.arzuro.pos.common.enums.SaleStatus;
import com.arzuro.pos.common.enums.StockMovementType;
import com.arzuro.pos.customer.entity.Customer;
import com.arzuro.pos.customer.repository.CustomerRepository;
import com.arzuro.pos.product.entity.Product;
import com.arzuro.pos.product.repository.ProductRepository;
import com.arzuro.pos.sale.dto.SaleHistoryResponse;
import com.arzuro.pos.sale.dto.SaleRequest;
import com.arzuro.pos.sale.dto.SaleResponse;
import com.arzuro.pos.sale.entity.Sale;
import com.arzuro.pos.sale.entity.SaleItem;
import com.arzuro.pos.sale.entity.SalePayment;
import com.arzuro.pos.sale.repository.SalePaymentRepository;
import com.arzuro.pos.sale.repository.SaleRepository;
import com.arzuro.pos.user.entity.User;
import com.arzuro.pos.user.repository.UserRepository;
import com.arzuro.pos.inventory.entity.StockMovement;
import com.arzuro.pos.inventory.repository.StockMovementRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final SalePaymentRepository salePaymentRepository;
    private final StockMovementRepository stockMovementRepository;
    private final AuditService auditService;

    public SaleService(
            SaleRepository saleRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository,
            SalePaymentRepository salePaymentRepository,
            StockMovementRepository stockMovementRepository,
            AuditService auditService
    ) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.salePaymentRepository = salePaymentRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.auditService = auditService;
    }
    private record SaleStockMovementDraft(
            Product product,
            BigDecimal quantityChange,
            BigDecimal quantityBefore,
            BigDecimal quantityAfter,
            BigDecimal unitCost
    ) {}


    @Transactional
    public SaleResponse createSale(
            SaleRequest request,
            String username
    ) {
        validateSaleRequest(request);

        User cashier = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated cashier not found"
                ));
        Customer customer = null;

        if (request.customerId() != null) {
            customer = customerRepository.findByIdForUpdate(request.customerId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                             "Customer not found: "+ request.customerId()
                    ));
        }

        if (request.paymentMethod() == PaymentMethod.CREDIT
                && customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A customer is required for a credit sale"
            );
        }

        BigDecimal discount = exactMoney(request.discountAmount(),"Discount");
        java.util.Map<Long, BigDecimal> requestedQuantities = new java.util.TreeMap<>();
        for (SaleRequest.SaleLineRequest line : request.items()) {
            if (line == null || line.productId() == null || line.productId() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Every line must have a valid product ID");
            }
            if (line.quantity() == null || line.quantity().signum() <= 0
                    || line.quantity().stripTrailingZeros().scale() > 3
                    || line.quantity().compareTo(new BigDecimal("999999999.999")) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Quantity must be positive and have at most 3 decimal places");
            }
            BigDecimal quantity = line.quantity().setScale(3, RoundingMode.UNNECESSARY);
            BigDecimal combined = requestedQuantities.merge(line.productId(), quantity, BigDecimal::add);
            if (combined.compareTo(new BigDecimal("999999999.999")) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Combined quantity exceeds the supported limit for a product");
            }
        }
        if (requestedQuantities.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A sale must contain at least one item");
        }

        List<SaleStockMovementDraft> movementDrafts = new ArrayList<>();

        Sale sale = new Sale();
        sale.setReceiptNumber("S-" + UUID.randomUUID());
        sale.setCashier(cashier);
        sale.setPaymentMethod(request.paymentMethod());
        sale.setStatus(SaleStatus.COMPLETED);
        sale.setCustomer(customer);

        BigDecimal subtotal =  new BigDecimal("0.00");
        BigDecimal totalCost =  new BigDecimal("0.00");


        for (var entry : requestedQuantities.entrySet()) {
            Long productId = entry.getKey();
            BigDecimal quantity = entry.getValue();
            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Product not found: " + productId
                    ));

            if (product.getStockQuantity() == null || product.getStockQuantity().signum() < 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Product has an invalid stock quantity: " + product.getName());
            }
            if (product.getSellingPrice() == null || product.getSellingPrice().signum() < 0
                    || product.getCostPrice() == null || product.getCostPrice().signum() < 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Product has an invalid price configuration: " + product.getName());
            }
            if (product.getStockQuantity().compareTo(quantity) < 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Insufficient stock for product: " + product.getName());
            }

            BigDecimal unitPrice = exactMoney(product.getSellingPrice(), "Product selling price");
            BigDecimal unitCost = exactMoney(product.getCostPrice(), "Product cost price");
            BigDecimal lineTotal = money(unitPrice.multiply(quantity));
            BigDecimal lineCost = money(unitCost.multiply(quantity));
            BigDecimal lineProfit = lineTotal.subtract(lineCost);

            SaleItem item = new SaleItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitSellingPrice(unitPrice);
            item.setUnitCostPrice(unitCost);
            item.setLineTotal(lineTotal);
            item.setLineCost(lineCost);
            item.setLineProfit(lineProfit);
            sale.addItem(item);

            subtotal = subtotal.add(lineTotal);
            totalCost = totalCost.add(lineCost);

            BigDecimal quantityBefore = product.getStockQuantity();
            BigDecimal quantityAfter = quantityBefore.subtract(quantity);
            // Defer mutating stock until all totals, tender, and credit checks pass.
            movementDrafts.add(new SaleStockMovementDraft(
                    product, quantity.negate(), quantityBefore, quantityAfter, unitCost
            ));
        }

        if (discount.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Discount cannot be negative");
        }
        if (discount.compareTo(subtotal) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Discount cannot exceed the subtotal");
        }
        BigDecimal total = money(subtotal.subtract(discount));
        BigDecimal profit = money(total.subtract(totalCost));
        sale.setSubtotal(money(subtotal));
        sale.setDiscountAmount(discount);
        sale.setTotalAmount(total);
        sale.setTotalCost(money(totalCost));
        sale.setGrossProfit(profit);

        BigDecimal amountPaid = request.paymentMethod() == PaymentMethod.CREDIT
                ? new BigDecimal("0.00") : total;
        BigDecimal amountDue = request.paymentMethod() == PaymentMethod.CREDIT
                ? total : new BigDecimal("0.00");
        BigDecimal changeGiven = new BigDecimal("0.00");

        if (request.paymentMethod() == PaymentMethod.CASH && request.cashReceived() != null) {
            BigDecimal cashReceived = exactMoney(request.cashReceived(), "Cash received");
            if (cashReceived.compareTo(total) < 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cash received must cover the sale total");
            }
            changeGiven = money(cashReceived.subtract(total));
        }
        if (request.paymentMethod() == PaymentMethod.CREDIT && customer != null
                && customer.getCreditLimit() != null) {
            // Use a pessimistic locking read rather than SUM on a normal consistent
            // read; under MySQL REPEATABLE_READ a prior query may otherwise leave a
            // stale snapshot even after waiting for the customer's lock.
            BigDecimal existingDue = saleRepository.findCustomerSalesForUpdate(customer.getId())
                    .stream()
                    .map(Sale::getAmountDue)
                    .filter(java.util.Objects::nonNull)
                    .reduce(new BigDecimal("0.00"), BigDecimal::add);
            BigDecimal projectedDue = existingDue.add(amountDue);
            if (projectedDue.compareTo(customer.getCreditLimit()) > 0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Customer credit limit would be exceeded");
            }
        }

        sale.setAmountPaid(amountPaid);
        sale.setAmountDue(amountDue);
        sale.setChangeGiven(changeGiven);
        sale.setPaymentStatus(amountDue.signum() == 0
                ? PaymentStatus.PAID
                : amountPaid.signum() == 0
                ? PaymentStatus.UNPAID
                : PaymentStatus.PARTIALLY_PAID);

        // Apply deductions only after business validation succeeds. The locked product
        // entities remain managed and are flushed with the sale in the same transaction.
        for (SaleStockMovementDraft draft : movementDrafts) {
            draft.product().setStockQuantity(draft.quantityAfter());
        }

        // Sale, stock deduction, stock-movement records, payment records and audit
        // events all commit or roll back together under this transaction.
        Sale saved = saleRepository.saveAndFlush(sale);
        for (SaleStockMovementDraft draft : movementDrafts) {
            StockMovement movement = new StockMovement();
            movement.setProduct(draft.product());
            movement.setPerformedBy(cashier);
            movement.setSale(saved);
            movement.setMovementType(StockMovementType.SALE);
            movement.setQuantityChange(draft.quantityChange());
            movement.setQuantityBefore(draft.quantityBefore());
            movement.setQuantityAfter(draft.quantityAfter());
            movement.setUnitCost(draft.unitCost());
            movement.setNote("Stock deducted for sale " + saved.getReceiptNumber());
            stockMovementRepository.save(movement);
        }
        if (amountPaid.signum() > 0) {
            SalePayment payment = new SalePayment();
            payment.setSale(saved);
            payment.setReceivedBy(cashier);
            payment.setAmount(amountPaid);
            payment.setPaymentMethod(request.paymentMethod());
            salePaymentRepository.save(payment);
        }
        auditService.record(username, "SALE_COMPLETED", saved.getReceiptNumber(),
                "Total=" + total.toPlainString() + "; payment=" + request.paymentMethod()
                        + "; change=" + changeGiven.toPlainString()
                        + "; lines=" + saved.getItems().size(), "sale");
        if (amountDue.signum() > 0) {
            auditService.record(username, "CUSTOMER_CREDIT_CREATED", saved.getReceiptNumber(),
                    "Outstanding amount=" + amountDue.toPlainString()
                            + "; customerId=" + customer.getId(), "credit");
        }

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public SaleHistoryResponse getSalesHistory(
            LocalDate from,
            LocalDate to,
            String cashier,
            PaymentMethod paymentMethod,
            PaymentStatus paymentStatus,
            int page,
            int size
    ) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "'from' date must not be after 'to' date"
            );
        }

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be between 1 and 100"
            );
        }

        LocalDateTime fromDate =
                from == null ? null : from.atStartOfDay();

        LocalDateTime toExclusive =
                to == null ? null : to.plusDays(1).atStartOfDay();

        String cashierFilter =
                cashier == null || cashier.isBlank()
                        ? null
                        : cashier.trim();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Sale> results = saleRepository.searchSales(
                fromDate,
                toExclusive,
                cashierFilter,
                paymentMethod,
                paymentStatus,
                pageable
        );

        return new SaleHistoryResponse(
                results.getContent().stream()
                        .map(this::toResponse)
                        .toList(),
                results.getNumber(),
                results.getSize(),
                results.getTotalElements(),
                results.getTotalPages(),
                results.isFirst(),
                results.isLast()
        );
    }

    @Transactional(readOnly = true)
    public SaleResponse getSaleById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sale not found: " + id
                ));

        return toResponse(sale);
    }

    @Transactional(readOnly = true)
    public SaleResponse getSaleByReceiptNumber(String receiptNumber) {
        Sale sale = saleRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receipt not found: " + receiptNumber
                ));

        return toResponse(sale);
    }

    private void validateSaleRequest(SaleRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sale request is required");
        }
        if (request.items() == null || request.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A sale must contain at least one item");
        }
        if (request.items().size() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A sale cannot contain more than 100 item lines");
        }
        if (request.paymentMethod() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment method is required");
        }
        if (request.discountAmount() == null || request.discountAmount().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Discount cannot be negative");
        }
        exactMoney(request.discountAmount(), "Discount");
        if (request.cashReceived() != null) {
            if (request.paymentMethod() != PaymentMethod.CASH) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cash received can only be supplied for CASH payments");
            }
            exactMoney(request.cashReceived(), "Cash received");
        }
    }

    private BigDecimal exactMoney(BigDecimal amount, String fieldName) {
        if (amount == null || amount.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " cannot be negative or null");
        }
        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    fieldName + " must have at most 2 decimal places");
        }
    }
    private BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private SaleResponse toResponse(Sale sale) {
        return new SaleResponse(
                sale.getId(),
                sale.getReceiptNumber(),
                sale.getCashier().getUserName(),
                sale.getSubtotal(),
                sale.getDiscountAmount(),
                sale.getTotalAmount(),
                sale.getTotalCost(),
                sale.getGrossProfit(),
                sale.getPaymentMethod(),
                sale.getStatus(),
                sale.getCreatedAt(),
                sale.getItems().stream()
                        .map(item -> new SaleResponse.SaleItemResponse(
                                item.getProduct().getId(),
                                item.getProduct().getName(),
                                item.getQuantity(),
                                item.getUnitSellingPrice(),
                                item.getUnitCostPrice(),
                                item.getLineTotal(),
                                item.getLineCost(),
                                item.getLineProfit()
                        ))
                        .toList(),
                sale.getCustomer() == null
                        ? null
                        : sale.getCustomer().getId(),

                sale.getCustomer() == null
                        ? null
                        : sale.getCustomer().getName(),
                        sale.getAmountPaid(),
                        sale.getAmountDue(),
                        sale.getPaymentStatus(),
                        sale.getChangeGiven() == null ? new BigDecimal("0.00") : sale.getChangeGiven()
        );
    }
}