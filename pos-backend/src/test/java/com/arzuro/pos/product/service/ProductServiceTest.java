package com.arzuro.pos.product.service;

import com.arzuro.pos.product.dto.ProductRequest;
import com.arzuro.pos.product.dto.ProductResponse;
import com.arzuro.pos.product.entity.Product;
import com.arzuro.pos.product.repository.ProductRepository;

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
public class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductRequest validRequest;

    @BeforeEach
    void setUp(){
        validRequest = new ProductRequest(
                "Milk",
                "123456789 ",
                "Dairy",
                new BigDecimal("1000.00"),
                new BigDecimal("1500.00"),
                new BigDecimal("20.000"),
                null
        );
    }

    // 1. Successful product creation
    @Test
    void create_ShouldSaveProduct_WhenRequestIsValid(){

        when(productRepository.existsByBarcode("123456789"))
                .thenReturn(false);

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.create(validRequest);

        assertNotNull(response);
        assertEquals("Milk",response.name());
        assertEquals("123456789", response.barcode());
        assertEquals("Dairy", response.category());
        assertEquals(
                new BigDecimal("1000.00"),
                response.costPrice()
        );
        assertEquals(
                new BigDecimal("1500.00"),
                response.sellingPrice()
        );
        verify(productRepository).save(any(Product.class));
    }
//    2. Duplicate barcode should be rejected
    @Test
    void create_ShouldThrowConflict_WhenBarcodeAlreadyExists(){
        when(productRepository.existsByBarcode("123456789"))
                .thenReturn(true);
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                ()-> productService.create(validRequest)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(productRepository, never()).save(any(Product.class));
    }
//    3. Find product by barcode
    @Test
    void findByBarcode_ShouldReturnProduct_WhenBarcodeExists(){
        Product product = createSampleProduct();
        when(productRepository.findByBarcode("123456789"))
                .thenReturn(Optional.of(product));

        ProductResponse response = productService.findByBarcode(" 123456789 ");

        assertNotNull(response);
        assertEquals("Milk", response.name());
        assertEquals("123456789", response.barcode());
        verify(productRepository).findByBarcode("123456789");
    }
//    4. Barcode not found
    @Test
    void findByBarcode_ShouldThrowNotFound_WhenBarcodeDoesNotExist(){
        when(productRepository.findByBarcode("999999"))
                .thenReturn(Optional.empty());
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.findByBarcode("999999")
        );
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
//    5. Find all products
    @Test
    void findAll_ShouldReturnAllProducts(){
        Product product = createSampleProduct();

        when(productRepository.findAll())
                .thenReturn(List.of(product));

        List<ProductResponse> responses = productService.findAll();

        assertEquals(1, responses.size());
        assertEquals("Milk", responses.get(0).name());
    }
//    6. Find product by ID when product does not exist
    @Test
    void findById_ShouldThrowNotFound_WhenProductDoesNotExist(){
        when(productRepository.findById(100L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.findById(100L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

    }
//    7. Delete product successfully
    @Test
    void delete_ShouldDeleteProduct_WhenProductExists(){
        Product product = createSampleProduct();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        productService.delete(1L);
        verify(productRepository).delete(product);
    }
    private Product createSampleProduct(){
        Product product = new Product();

        product.setId(1L);
        product.setName("Milk");
        product.setBarcode("123456789");
        product.setCategory("Dairy");
        product.setCostPrice(new BigDecimal("1000.00"));
        product.setSellingPrice(new BigDecimal("1500.00"));
        product.setStockQuantity(new BigDecimal("20.000"));

        return product;
    }
}
