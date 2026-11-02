
package com.arzuro.pos.dashboard.controller;

import com.arzuro.pos.dashboard.dto.InventoryDashboardResponse;
import com.arzuro.pos.dashboard.dto.RecentSaleResponse;
import com.arzuro.pos.dashboard.dto.SalesDashboardResponse;
import com.arzuro.pos.dashboard.dto.SalesTrendPoint;
import com.arzuro.pos.dashboard.service.DashboardService;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/sales")
    @PreAuthorize("hasRole('ADMIN')")
    public SalesDashboardResponse getSalesDashboard() {
        return dashboardService.getSalesDashboard();
    }
    @GetMapping("/inventory")
    @PreAuthorize("hasRole('ADMIN')")
    public InventoryDashboardResponse getInventoryDashboard() {
        return dashboardService.getInventoryDashboard();
    }

    @GetMapping("/recent-sales")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<RecentSaleResponse> getRecentSales(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return dashboardService.getRecentSales(page, size);
    }

    @GetMapping("/sales-trend")
    @PreAuthorize("hasRole('ADMIN')")
    public List<SalesTrendPoint> getSalesTrend(
            @RequestParam(defaultValue = "7d") String period
    ) {
        return dashboardService.getSalesTrend(period);
    }



}
