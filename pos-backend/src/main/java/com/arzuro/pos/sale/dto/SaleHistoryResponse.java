package com.arzuro.pos.sale.dto;

import java.util.List;

public record SaleHistoryResponse(
        List<SaleResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {}