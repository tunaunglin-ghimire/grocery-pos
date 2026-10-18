
package com.arzuro.pos.dashboard.service;

import com.arzuro.pos.common.enums.SaleStatus;
import com.arzuro.pos.dashboard.dto.RecentSaleResponse;
import com.arzuro.pos.dashboard.dto.SalesDashboardResponse;
import com.arzuro.pos.dashboard.dto.SalesTrendPoint;
import com.arzuro.pos.product.entity.Product;
import com.arzuro.pos.product.repository.ProductRepository;
import com.arzuro.pos.sale.entity.Sale;
import com.arzuro.pos.sale.repository.SaleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.arzuro.pos.dashboard.dto.InventoryDashboardResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    public DashboardService(SaleRepository saleRepository ,ProductRepository productRepository) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
    }


    @Transactional(readOnly = true)
    public InventoryDashboardResponse getInventoryDashboard() {
        List<Product> products = productRepository.findAll();

        long totalProducts = products.size();

        long productsInStock = products.stream()
                .filter(p -> p.getStockQuantity()
                        .compareTo(BigDecimal.ZERO) > 0)
                .count();

        long lowStockProducts = products.stream()
                .filter(p -> p.getStockQuantity()
                        .compareTo(BigDecimal.ZERO) > 0)
                .filter(p -> p.getStockQuantity()
                        .compareTo(p.getMinimumStockQuantity()) <= 0)
                .count();

        long outOfStockProducts = products.stream()
                .filter(p -> p.getStockQuantity()
                        .compareTo(BigDecimal.ZERO) <= 0)
                .count();

        BigDecimal totalUnitsInStock = products.stream()
                .map(Product::getStockQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalInventoryCostValue = products.stream()
                .map(p -> p.getCostPrice().multiply(p.getStockQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new InventoryDashboardResponse(
                totalProducts,
                productsInStock,
                lowStockProducts,
                outOfStockProducts,
                totalUnitsInStock,
                totalInventoryCostValue
        );
    }


    @Transactional(readOnly = true)
    public Page<RecentSaleResponse> getRecentSales(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must be zero or greater"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Size must be between 1 and 100"
            );
        }

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Sale> sales = saleRepository.findRecentSales(pageable);

        return sales.map(sale -> new RecentSaleResponse(
                sale.getId(),
                sale.getReceiptNumber(),
                sale.getCashier().getName(),
                sale.getTotalAmount(),
                sale.getAmountPaid(),
                sale.getAmountDue(),
                sale.getPaymentMethod(),
                sale.getPaymentStatus(),
                sale.getStatus(),
                sale.getCreatedAt()
        ));
    }

    @Transactional(readOnly = true)
    public List<SalesTrendPoint> getSalesTrend(String period) {
        int days = switch (period == null ? "" : period.toLowerCase()) {
            case "7d" -> 7;
            case "30d" -> 30;
            default -> throw new IllegalArgumentException(
                    "Period must be 7d or 30d"
            );
        };

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(days - 1L);

        LocalDateTime fromDate = startDate.atStartOfDay();
        LocalDateTime toExclusive = today.plusDays(1).atStartOfDay();

        List<Object[]> rows = saleRepository.getDailySalesTrend(
                SaleStatus.COMPLETED,
                fromDate,
                toExclusive
        );

        Map<LocalDate, SalesTrendPoint> dailyResults = new HashMap<>();

        for (Object[] row : rows) {
            LocalDate date = ((java.sql.Date) row[0]).toLocalDate();

            BigDecimal revenue = (BigDecimal) row[1];
            long transactions = ((Number) row[2]).longValue();
            BigDecimal grossProfit = (BigDecimal) row[3];

            dailyResults.put(date, new SalesTrendPoint(
                    date, revenue, transactions, grossProfit
            ));
        }

        List<SalesTrendPoint> result = new ArrayList<>();

        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);

            result.add(dailyResults.getOrDefault(
                    date,
                    new SalesTrendPoint(
                            date,
                            BigDecimal.ZERO,
                            0,
                            BigDecimal.ZERO
                    )
            ));
        }

        return result;
    }



    @Transactional(readOnly = true)
    public SalesDashboardResponse getSalesDashboard() {
        LocalDate today = LocalDate.now();

        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime tomorrowStart = today.plusDays(1).atStartOfDay();
        LocalDateTime yesterdayStart = today.minusDays(1).atStartOfDay();

        BigDecimal todayRevenue = saleRepository.sumRevenue(
                SaleStatus.COMPLETED,
                todayStart,
                tomorrowStart
        );

        BigDecimal yesterdayRevenue = saleRepository.sumRevenue(
                SaleStatus.COMPLETED,
                yesterdayStart,
                todayStart
        );

        long todayTransactions = saleRepository.countSales(
                SaleStatus.COMPLETED,
                todayStart,
                tomorrowStart
        );

        BigDecimal todayGrossProfit = saleRepository.sumGrossProfit(
                SaleStatus.COMPLETED,
                todayStart,
                tomorrowStart
        );

        BigDecimal averageSaleValue = todayTransactions == 0
                ? BigDecimal.ZERO
                : todayRevenue.divide(
                BigDecimal.valueOf(todayTransactions),
                2,
                RoundingMode.HALF_UP
        );

        BigDecimal revenueChangePercent;

        if (yesterdayRevenue.compareTo(BigDecimal.ZERO) == 0) {
            revenueChangePercent = BigDecimal.ZERO;
        } else {
            revenueChangePercent = todayRevenue
                    .subtract(yesterdayRevenue)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            yesterdayRevenue,
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        return new SalesDashboardResponse(
                todayRevenue,
                yesterdayRevenue,
                todayTransactions,
                averageSaleValue,
                todayGrossProfit,
                revenueChangePercent
        );
    }
}
