package com.arzuro.pos.inventory.controller;

import com.arzuro.pos.common.enums.StockMovementType;
import com.arzuro.pos.inventory.dto.*;
import com.arzuro.pos.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/receive")
    public StockMovementResponse receiveStock(
            @Valid @RequestBody StockReceiptRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return inventoryService.receiveStock(
                request,
                userDetails.getUsername()
        );
    }

    @PostMapping("/write-off")
    public StockMovementResponse writeOffStock(
            @Valid @RequestBody StockWriteOffRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return inventoryService.writeOffStock(
                request,
                userDetails.getUsername()
        );
    }

    @PostMapping("/adjustment")
    public StockMovementResponse adjustStock(
            @Valid @RequestBody StockAdjustmentRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return inventoryService.adjustStock(
                request,
                userDetails.getUsername()
        );
    }
    @GetMapping("/low-stock")
    public List<LowStockProductResponse> getLowStockProducts() {
        return inventoryService.getLowStockProducts();
    }
    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public InventorySummaryResponse getInventorySummary() {
        return inventoryService.getInventorySummary();
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/movements")
    public Page<StockMovementResponse> getMovements(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) StockMovementType movementType,
            @RequestParam(required = false) String performedBy,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return inventoryService.getMovements(
                productId,
                movementType,
                performedBy,
                from,
                to,
                page,
                size
        );
    }
}