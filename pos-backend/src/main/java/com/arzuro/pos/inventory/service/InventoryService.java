package com.arzuro.pos.inventory.service;

import com.arzuro.pos.common.enums.StockMovementType;
import com.arzuro.pos.inventory.dto.*;
import com.arzuro.pos.inventory.entity.StockMovement;
import com.arzuro.pos.inventory.repository.StockMovementRepository;
import com.arzuro.pos.product.entity.Product;
import com.arzuro.pos.product.repository.ProductRepository;
import com.arzuro.pos.user.entity.User;
import com.arzuro.pos.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final StockMovementRepository movementRepository;

    public InventoryService(
            ProductRepository productRepository,
            UserRepository userRepository,
            StockMovementRepository movementRepository
    ) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.movementRepository = movementRepository;
    }

    @Transactional
    public StockMovementResponse receiveStock(
            StockReceiptRequest request,
            String username
    ) {
        Product product = getLockedProduct(request.productId());
        User user = getUser(username);

        BigDecimal before = product.getStockQuantity();
        BigDecimal after = before.add(request.quantity());

        // Update stock and latest purchase cost.
        product.setStockQuantity(after);
        product.setCostPrice(request.unitCost());

        productRepository.save(product);

        StockMovement movement = createMovement(
                product,
                user,
                StockMovementType.STOCK_RECEIVED,
                request.quantity(),
                before,
                after,
                request.unitCost(),
                request.note()
        );

        return StockMovementResponse.from(
                movementRepository.save(movement)
        );
    }

    @Transactional
    public StockMovementResponse writeOffStock(
            StockWriteOffRequest request,
            String username
    ) {
        Product product = getLockedProduct(request.productId());
        User user = getUser(username);

        BigDecimal before = product.getStockQuantity();

        if (before.compareTo(request.quantity()) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient stock for this write-off"
            );
        }

        BigDecimal after = before.subtract(request.quantity());

        product.setStockQuantity(after);
        productRepository.save(product);

        StockMovementType type =
                request.reason()
                        == StockWriteOffRequest.WriteOffReason.DAMAGE
                        ? StockMovementType.DAMAGE
                        : StockMovementType.EXPIRY;

        StockMovement movement = createMovement(
                product,
                user,
                type,
                request.quantity().negate(),
                before,
                after,
                product.getCostPrice(),
                request.note()
        );

        return StockMovementResponse.from(
                movementRepository.save(movement)
        );
    }

    @Transactional
    public StockMovementResponse adjustStock(
            StockAdjustmentRequest request,
            String username
    ) {
        Product product = getLockedProduct(request.productId());
        User user = getUser(username);

        BigDecimal change = request.quantityChange();

        if (change.compareTo(BigDecimal.ZERO) == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity change cannot be zero"
            );
        }

        BigDecimal before = product.getStockQuantity();
        BigDecimal after = before.add(change);

        if (after.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Stock cannot become negative"
            );
        }

        product.setStockQuantity(after);
        productRepository.save(product);

        StockMovementType type = change.compareTo(BigDecimal.ZERO) > 0
                ? StockMovementType.ADJUSTMENT_INCREASE
                : StockMovementType.ADJUSTMENT_DECREASE;

        String reasonNote = request.reason().name();

        if (request.note() != null && !request.note().isBlank()) {
            reasonNote += " - " + request.note().trim();
        }

        StockMovement movement = createMovement(
                product,
                user,
                type,
                change,
                before,
                after,
                product.getCostPrice(),
                reasonNote
        );

        return StockMovementResponse.from(
                movementRepository.save(movement)
        );
    }

    @Transactional
    public Page<StockMovementResponse> getMovements(
            Long productId,
            StockMovementType movementType,
            String performedBy,
            LocalDate from,
            LocalDate to,
            int page,
            int size
    ) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be zero or greater"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "From date cannot be after to date"
            );
        }

        LocalDateTime fromDate =
                from != null ? from.atStartOfDay() : null;

        LocalDateTime toExclusive =
                to != null ? to.plusDays(1).atStartOfDay() : null;

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        return movementRepository.searchMovements(
                productId,
                movementType,
                normalizeUsername(performedBy),
                fromDate,
                toExclusive,
                pageable
        ).map(StockMovementResponse::from);
    }

    private Product getLockedProduct(Long productId) {
        return productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found: " + productId
                ));
    }

    private User getUser(String username) {
        return userRepository.findByUserName(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Authenticated user not found"
                ));
    }
    @Transactional(readOnly = true)
    public List<LowStockProductResponse> getLowStockProducts() {
        return productRepository.findLowStockProducts()
                .stream()
                .map(LowStockProductResponse::from)
                .toList();
    }
    @Transactional(readOnly = true)
    public InventorySummaryResponse getInventorySummary() {
        List<Product> products = productRepository.findAll();

        long totalProducts = products.size();

        long productsInStock = products.stream()
                .filter(p -> p.getStockQuantity()
                        .compareTo(BigDecimal.ZERO) > 0)
                .count();

        long lowStockProducts = products.stream()
                .filter(p -> p.getStockQuantity()
                        .compareTo(p.getMinimumStockQuantity()) <= 0)
                .filter(p -> p.getStockQuantity()
                        .compareTo(BigDecimal.ZERO) > 0)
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

        return new InventorySummaryResponse(
                totalProducts,
                productsInStock,
                lowStockProducts,
                outOfStockProducts,
                totalUnitsInStock,
                totalInventoryCostValue
        );
    }

    private StockMovement createMovement(
            Product product,
            User user,
            StockMovementType type,
            BigDecimal change,
            BigDecimal before,
            BigDecimal after,
            BigDecimal unitCost,
            String note
    ) {
        StockMovement movement = new StockMovement();

        movement.setProduct(product);
        movement.setPerformedBy(user);
        movement.setMovementType(type);
        movement.setQuantityChange(change);
        movement.setQuantityBefore(before);
        movement.setQuantityAfter(after);
        movement.setUnitCost(unitCost);
        movement.setNote(
                note != null && !note.isBlank()
                        ? note.trim()
                        : null
        );

        return movement;
    }

    private String normalizeUsername(String username) {
        return username != null && !username.isBlank()
                ? username.trim()
                : null;
    }
}