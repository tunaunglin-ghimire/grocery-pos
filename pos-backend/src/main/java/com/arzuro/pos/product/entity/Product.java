package com.arzuro.pos.product.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name= "products",
        uniqueConstraints = {
                @UniqueConstraint(
                        name="uk_products_barcode",
                        columnNames = "barcode"
                )
        }
)
@Setter
@Getter
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 100)
    private String barcode;

    @Column(length = 100)
    private String category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @Column(nullable = false,precision = 12, scale = 3)
    private  BigDecimal stockQuantity;

    @Column(
            name = "minimum_stock_quantity",
            precision = 12,
            scale = 3,
            nullable = false
    )
    private BigDecimal minimumStockQuantity = BigDecimal.ZERO;

    @Column(length = 500)
    private String imageUrl;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createAt;

    @PrePersist
    protected void onCreate(){
        createAt = LocalDateTime.now();
    }

}
