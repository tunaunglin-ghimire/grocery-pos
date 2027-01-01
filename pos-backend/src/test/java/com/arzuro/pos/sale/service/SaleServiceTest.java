
package com.arzuro.pos.sale.service;

import com.arzuro.pos.audit.service.AuditService;
import com.arzuro.pos.common.enums.PaymentMethod;
import com.arzuro.pos.common.enums.PaymentStatus;
import com.arzuro.pos.customer.entity.Customer;
import com.arzuro.pos.customer.repository.CustomerRepository;
import com.arzuro.pos.inventory.entity.StockMovement;
import com.arzuro.pos.inventory.repository.StockMovementRepository;
import com.arzuro.pos.product.entity.Product;
import com.arzuro.pos.product.repository.ProductRepository;
import com.arzuro.pos.sale.dto.SaleRequest;
import com.arzuro.pos.sale.dto.SaleResponse;
import com.arzuro.pos.sale.entity.Sale;
import com.arzuro.pos.sale.entity.SalePayment;
import com.arzuro.pos.sale.repository.SalePaymentRepository;
import com.arzuro.pos.sale.repository.SaleRepository;
import com.arzuro.pos.user.entity.User;
import com.arzuro.pos.user.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private SalePaymentRepository salePaymentRepository;
    @Mock
    private AuditService auditService;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @InjectMocks
    private SaleService saleService;

    private User cashier;
    private Product product;
    private Customer customer;

    @BeforeEach
    void setUp() {

        cashier = new User();
        cashier.setId(1);
        cashier.setName("Test Cashier");
        cashier.setUserName("cashier");

        product = new Product();
        product.setId(10L);
        product.setName("Milk");
        product.setBarcode("123456789");
        product.setCostPrice(new BigDecimal("1000.00"));
        product.setSellingPrice(new BigDecimal("1500.00"));
        product.setStockQuantity(new BigDecimal("10.000"));

        customer = new Customer();
        customer.setId(5L);
        customer.setName("Test Customer");
        customer.setCreditLimit(new BigDecimal("10000.00"));
    }

    // ------------------------------------------------
    // 1. Successful cash sale
    // ------------------------------------------------

    @Test
    void createSale_ShouldCreateSale_WhenCashPaymentIsValid() {

                    when(userRepository.findByUserName("cashier"))
                    .thenReturn(Optional.of(cashier));
                when(productRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(product));
        mockSaleSave();

        SaleResponse response = saleService.createSale(
                validRequest(PaymentMethod.CASH, null),
                "cashier"
        );

        assertNotNull(response);

        assertEquals(
                new BigDecimal("3000.00"),
                response.subtotal()
        );

        assertEquals(
                new BigDecimal("200.00"),
                response.discountAmount()
        );

        assertEquals(
                new BigDecimal("2800.00"),
                response.totalAmount()
        );

        assertEquals(
                new BigDecimal("2000.00"),
                response.totalCost()
        );

        assertEquals(
                new BigDecimal("800.00"),
                response.grossProfit()
        );

        assertEquals(
                new BigDecimal("2800.00"),
                response.amountPaid()
        );

        assertEquals(
                0,
                new BigDecimal("0.00").compareTo(response.amountDue())
        );


        assertEquals(PaymentStatus.PAID, response.paymentStatus());

        // Verify stock deduction
        assertEquals(
                new BigDecimal("8.000"),
                product.getStockQuantity()
        );

        // Verify database operations
        verify(saleRepository).saveAndFlush(any(Sale.class));
        verify(salePaymentRepository).save(any(SalePayment.class));
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    // ------------------------------------------------
    // 2. Successful KBZPay sale
    // ------------------------------------------------

    @Test
    void createSale_ShouldCreateSale_WhenKBZPayPaymentIsValid() {

                    when(userRepository.findByUserName("cashier"))
                    .thenReturn(Optional.of(cashier));
                when(productRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(product));
        mockSaleSave();

        SaleResponse response = saleService.createSale(
                validRequest(PaymentMethod.KBZPAY, null),
                "cashier"
        );

        assertEquals(PaymentMethod.KBZPAY, response.paymentMethod());
        assertEquals(PaymentStatus.PAID, response.paymentStatus());

        verify(salePaymentRepository).save(
                argThat(payment ->
                        payment.getPaymentMethod() == PaymentMethod.KBZPAY
                                && payment.getAmount().compareTo(
                                new BigDecimal("2800.00")
                        ) == 0
                )
        );
    }

    // ------------------------------------------------
    // 3. Successful credit sale
    // ------------------------------------------------

    @Test
    void createSale_ShouldCreateOutstandingBalance_WhenCreditSaleIsValid() {

                    when(userRepository.findByUserName("cashier"))
                    .thenReturn(Optional.of(cashier));
                when(productRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(product));

        when(customerRepository.findByIdForUpdate(5L))
                .thenReturn(Optional.of(customer));
        when(saleRepository.findCustomerSalesForUpdate(5L))
                .thenReturn(List.of());

        mockSaleSave();

        SaleResponse response = saleService.createSale(
                validRequest(PaymentMethod.CREDIT, 5L),
                "cashier"
        );

        assertEquals(PaymentMethod.CREDIT, response.paymentMethod());

        assertEquals(
                new BigDecimal("0.00"),
                response.amountPaid()
        );

        assertEquals(
                new BigDecimal("2800.00"),
                response.amountDue()
        );

        assertEquals(PaymentStatus.UNPAID, response.paymentStatus());

        assertEquals(5L, response.customerId());

        verify(saleRepository).saveAndFlush(any(Sale.class));

        // Credit sale should not create an initial payment record.
        verify(salePaymentRepository, never())
                .save(any(SalePayment.class));
    }

    // ------------------------------------------------
    // 4. Cashier not found
    // ------------------------------------------------

    @Test
    void createSale_ShouldThrowUnauthorized_WhenCashierDoesNotExist() {

        when(userRepository.findByUserName("unknown"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> saleService.createSale(
                        validRequest(PaymentMethod.CASH, null),
                        "unknown"
                )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatusCode()
        );

        verify(saleRepository, never()).saveAndFlush(any());
    }

    // ------------------------------------------------
    // 5. Customer not found
    // ------------------------------------------------

    @Test
    void createSale_ShouldThrowNotFound_WhenCustomerDoesNotExist() {

                    when(userRepository.findByUserName("cashier"))
                    .thenReturn(Optional.of(cashier));

        when(customerRepository.findByIdForUpdate(5L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> saleService.createSale(
                        validRequest(PaymentMethod.CREDIT, 5L),
                        "cashier"
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }

    // ------------------------------------------------
    // 6. Credit sale without customer
    // ------------------------------------------------

    @Test
    void createSale_ShouldThrowBadRequest_WhenCreditHasNoCustomer() {

                    when(userRepository.findByUserName("cashier"))
                    .thenReturn(Optional.of(cashier));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> saleService.createSale(
                        validRequest(PaymentMethod.CREDIT, null),
                        "cashier"
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(productRepository, never()).findByIdForUpdate(any());
        verify(saleRepository, never()).saveAndFlush(any());
    }

    // ------------------------------------------------
    // 7. Insufficient stock
    // ------------------------------------------------

    @Test
    void createSale_ShouldThrowConflict_WhenStockIsInsufficient() {

                    when(userRepository.findByUserName("cashier"))
                    .thenReturn(Optional.of(cashier));
                when(productRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(product));

        SaleRequest request = new SaleRequest(
                List.of(
                        new SaleRequest.SaleLineRequest(
                                10L,
                                new BigDecimal("15.000")
                        )
                ),
                PaymentMethod.CASH,
                BigDecimal.ZERO,
                null,
                new BigDecimal("25000.00")
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> saleService.createSale(request, "cashier")
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        verify(saleRepository, never()).saveAndFlush(any());
        verify(salePaymentRepository, never()).save(any());
    }

    // ------------------------------------------------
    // 8. Zero quantity
    // ------------------------------------------------

    @Test
    void createSale_ShouldThrowBadRequest_WhenQuantityIsZero() {

                    when(userRepository.findByUserName("cashier"))
                    .thenReturn(Optional.of(cashier));

        SaleRequest request = new SaleRequest(
                List.of(
                        new SaleRequest.SaleLineRequest(
                                10L,
                                BigDecimal.ZERO
                        )
                ),
                PaymentMethod.CASH,
                BigDecimal.ZERO,
                null,
                new BigDecimal("1000.00")
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> saleService.createSale(request, "cashier")
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(saleRepository, never()).saveAndFlush(any());
    }

    // ------------------------------------------------
    // 9. Negative discount
    // ------------------------------------------------

    @Test
    void createSale_ShouldThrowBadRequest_WhenDiscountIsNegative() {


        SaleRequest request = new SaleRequest(
                List.of(
                        new SaleRequest.SaleLineRequest(
                                10L,
                                BigDecimal.ONE
                        )
                ),
                PaymentMethod.CASH,
                new BigDecimal("-100.00"),
                null,
                new BigDecimal("2000.00")
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> saleService.createSale(request, "cashier")
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(productRepository, never()).findByIdForUpdate(any());
    }

    // ------------------------------------------------
    // 10. Discount greater than subtotal
    // ------------------------------------------------

    @Test
    void createSale_ShouldThrowBadRequest_WhenDiscountExceedsSubtotal() {

                    when(userRepository.findByUserName("cashier"))
                    .thenReturn(Optional.of(cashier));
                when(productRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.of(product));

        SaleRequest request = new SaleRequest(
                List.of(
                        new SaleRequest.SaleLineRequest(
                                10L,
                                BigDecimal.ONE
                        )
                ),
                PaymentMethod.CASH,
                new BigDecimal("2000.00"),
                null,
                new BigDecimal("2000.00")
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> saleService.createSale(request, "cashier")
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                exception.getStatusCode()
        );

        verify(saleRepository, never()).saveAndFlush(any());
    }

    // ------------------------------------------------
    // 11. Product not found
    // ------------------------------------------------

    @Test
    void createSale_ShouldThrowNotFound_WhenProductDoesNotExist() {

        when(userRepository.findByUserName("cashier"))
                .thenReturn(Optional.of(cashier));

        when(productRepository.findByIdForUpdate(10L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> saleService.createSale(
                        validRequest(PaymentMethod.CASH, null),
                        "cashier"
                )
        );

        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verify(saleRepository, never()).saveAndFlush(any());
    }
    private User createCashier() {
        User cashier = new User();
        cashier.setUserName("cashier");
        return cashier;
    }

    // ------------------------------------------------
    // Helper methods
    // ------------------------------------------------


    private void mockSaleSave() {
        when(saleRepository.saveAndFlush(any(Sale.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private SaleRequest validRequest(
            PaymentMethod paymentMethod,
            Long customerId
    ) {
        return new SaleRequest(
                List.of(
                        new SaleRequest.SaleLineRequest(
                                10L,
                                new BigDecimal("2.000")
                        )
                ),
                paymentMethod,
                new BigDecimal("200.00"),
                customerId,
                paymentMethod == PaymentMethod.CASH
                        ? new BigDecimal("3000.00")
                        : null
        );
    }
}
