
package com.arzuro.pos.dashboard.dto;

import java.math.BigDecimal;

public record SalesDashboardResponse(
        BigDecimal todayRevenue,
        BigDecimal yesterdayRevenue,
        long todayTransactions,
        BigDecimal averageSaleValue,
        BigDecimal todayGrossProfit,
        BigDecimal revenueChangePercent
) {}
