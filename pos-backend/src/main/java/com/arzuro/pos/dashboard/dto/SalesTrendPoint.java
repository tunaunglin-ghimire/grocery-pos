
package com.arzuro.pos.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesTrendPoint(
        LocalDate date,
        BigDecimal revenue,
        long transactions,
        BigDecimal grossProfit
) {}
