package com.arzuro.pos.inventory.repository;

import com.arzuro.pos.common.enums.StockMovementType;
import com.arzuro.pos.inventory.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, Long> {

    Page<StockMovement> findByProductIdOrderByCreatedAtDesc(
            Long productId,
            Pageable pageable
    );

    @Query("""
        SELECT m FROM StockMovement m
        WHERE (:productId IS NULL OR m.product.id = :productId)
          AND (:movementType IS NULL OR m.movementType = :movementType)
          AND (:performedBy IS NULL OR m.performedBy.userName = :performedBy)
          AND (:fromDate IS NULL OR m.createdAt >= :fromDate)
          AND (:toExclusive IS NULL OR m.createdAt < :toExclusive)
        """)
    Page<StockMovement> searchMovements(
            @Param("productId") Long productId,
            @Param("movementType") StockMovementType movementType,
            @Param("performedBy") String performedBy,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toExclusive") LocalDateTime toExclusive,
            Pageable pageable
    );
}