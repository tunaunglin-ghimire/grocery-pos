package com.arzuro.pos.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest (

        @NotBlank(message = "Product name is required")
        @Size(max = 150)
    String name,

        @Size(max = 100)
    String barcode,

        @Size(max = 100)
    String category,

        @NotNull(message = "Cost price is required")
        @DecimalMin(value = "0.00")
    BigDecimal costPrice,

        @NotNull(message = "Selling price is required")
        @DecimalMin(value = "0.00")
    BigDecimal sellingPrice,

        @NotNull(message = "Stock Quantity is required")
        @DecimalMin(value = "0.000")
    BigDecimal stockQuantity,

        @Size(max = 500)
    String imageUrl

    ){

}
