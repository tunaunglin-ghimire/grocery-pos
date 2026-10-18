package com.arzuro.pos.sale.service;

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

    public SaleService(
            SaleRepository saleRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            CustomerRepository customerRepository,
            SalePaymentRepository salePaymentRepository,
            StockMovementRepository stockMovementRepository
    ) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.salePaymentRepository = salePaymentRepository;
        this.stockMovementRepository = stockMovementRepository;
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
        User cashier = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated cashier not found"
                ));
        Customer customer = null;

        if (request.customerId() != null) {
            customer = customerRepository.findById(request.customerId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Customer not found"
                    ));
        }

        if (request.paymentMethod() == PaymentMethod.CREDIT
                && customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A customer is required for a credit sale"
            );
        }

        if (request.discountAmount() == null
                || request.discountAmount().signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Discount cannot be negative"
            );
        }

        Sale sale = new Sale();
        sale.setReceiptNumber("S-" + UUID.randomUUID());
        sale.setCashier(cashier);
        sale.setPaymentMethod(request.paymentMethod());
        sale.setStatus(SaleStatus.COMPLETED);
        sale.setCustomer(customer);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;

        // Process in ascending product-ID order to reduce deadlock risk.
        var lines = new ArrayList<>(request.items());
        lines.sort(java.util.Comparator.comparing(
                SaleRequest.SaleLineRequest::productId
        ));
        List<SaleStockMovementDraft> movementDrafts = new ArrayList<>();

        for (SaleRequest.SaleLineRequest line : lines) {

            Product product = productRepository
                    .findByIdForUpdate(line.productId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + line.productId()
                    ));

            BigDecimal quantity = line.quantity();

            if (quantity == null || quantity.signum() <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Quantity must be greater than zero"
                );
            }

            if (product.getStockQuantity().compareTo(quantity) < 0) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for product: "
                                + product.getName()
                );
            }

            BigDecimal unitPrice = product.getSellingPrice();
            BigDecimal unitCost = product.getCostPrice();

            BigDecimal lineTotal = unitPrice.multiply(quantity)
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal lineCost = unitCost.multiply(quantity)
                    .setScale(2, RoundingMode.HALF_UP);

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



            // Stock is updated inside the same transaction.
            BigDecimal quantityBefore = product.getStockQuantity();
            BigDecimal unitCostSnapshot = product.getCostPrice();

            BigDecimal quantityAfter =
                    quantityBefore.subtract(line.quantity());

            product.setStockQuantity(quantityAfter);

            movementDrafts.add(new SaleStockMovementDraft(
                    product,
                    line.quantity().negate(),
                    quantityBefore,
                    quantityAfter,
                    unitCostSnapshot
            ));
        }

        BigDecimal discount = request.discountAmount();

        if (discount.compareTo(subtotal) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Discount cannot exceed the subtotal"
            );
        }

        BigDecimal total = subtotal.subtract(discount);
        BigDecimal profit = total.subtract(totalCost);


        sale.setSubtotal(subtotal);
        sale.setDiscountAmount(discount);
        sale.setTotalAmount(total);
        sale.setTotalCost(totalCost);
        sale.setGrossProfit(profit);


        BigDecimal amountPaid;
        BigDecimal amountDue;

        if (request.paymentMethod() == PaymentMethod.CREDIT) {
            amountPaid = BigDecimal.ZERO;
            amountDue = total;
        } else {
            amountPaid = total;
            amountDue = BigDecimal.ZERO;
        }

        sale.setAmountPaid(amountPaid);
        sale.setAmountDue(amountDue);

        sale.setPaymentStatus(
                amountPaid.compareTo(total) == 0
                        ? PaymentStatus.PAID
                        : amountPaid.signum() == 0
                        ? PaymentStatus.UNPAID
                        : PaymentStatus.PARTIALLY_PAID
        );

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

            movement.setNote("Stock deducted for sale "
                    + saved.getReceiptNumber());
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
                        sale.getPaymentStatus()
        );
    }
}