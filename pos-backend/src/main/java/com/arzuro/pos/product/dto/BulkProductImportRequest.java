package com.arzuro.pos.product.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BulkProductImportRequest(
        @NotEmpty(message = "At least One product is required")
        List<@NotNull @Valid ProductRequest> products
) {
}
