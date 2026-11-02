package com.arzuro.pos.cart.dto;

import com.arzuro.pos.sale.dto.SaleRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record HeldCartRequest(
        @NotBlank @Size(max = 120) String label,
        @Positive Long customerId,
        @NotEmpty @Size(max = 100) List<SaleRequest.SaleLineRequest> items
) { }
