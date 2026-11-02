package com.arzuro.pos.sale.repository;

import com.arzuro.pos.common.enums.PaymentMethod;
import com.arzuro.pos.common.enums.PaymentStatus;
import com.arzuro.pos.common.enums.SaleStatus;
import com.arzuro.pos.sale.entity.Sale;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Sale s WHERE s.id = :id")
    Optional<Sale> findByIdForUpdate(@Param("id") Long id);

    // Locking read avoids a stale REPEATABLE_READ snapshot during credit-limit checks.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Sale s WHERE s.customer.id = :customerId ORDER BY s.id")
    List<Sale> findCustomerSalesForUpdate(@Param("customerId") Long customerId);

    @Query("""
    SELECT COALESCE(SUM(s.amountDue), 0)
    FROM Sale s
    WHERE s.customer.id = :customerId
    """)
    BigDecimal getCustomerOutstandingBalance(
            @Param("customerId") Long customerId
    );
    Optional<Sale> findByReceiptNumber(String receiptNumber);

    @Query(
            value = """
            SELECT s
            FROM Sale s
            WHERE (:fromDate IS NULL OR s.createdAt >= :fromDate)
              AND (:toExclusive IS NULL OR s.createdAt < :toExclusive)
              AND (:cashier IS NULL OR s.cashier.userName = :cashier)
              AND (:paymentMethod IS NULL
                   OR s.paymentMethod = :paymentMethod)
              AND (:paymentStatus IS NULL
                   OR s.paymentStatus = :paymentStatus)
            """,
            countQuery = """
            SELECT COUNT(s)
            FROM Sale s
            WHERE (:fromDate IS NULL OR s.createdAt >= :fromDate)
              AND (:toExclusive IS NULL OR s.createdAt < :toExclusive)
              AND (:cashier IS NULL OR s.cashier.userName = :cashier)
              AND (:paymentMethod IS NULL
                   OR s.paymentMethod = :paymentMethod)
              AND (:paymentStatus IS NULL
                   OR s.paymentStatus = :paymentStatus)
            """
    )
    Page<Sale> searchSales(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toExclusive") LocalDateTime toExclusive,
            @Param("cashier") String cashier,
            @Param("paymentMethod") PaymentMethod paymentMethod,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            Pageable pageable
    );

    @Query("""
    SELECT COALESCE(SUM(s.totalAmount), 0)
    FROM Sale s
    WHERE s.status = :status
      AND s.createdAt >= :fromDate
      AND s.createdAt < :toExclusive
    """)
    BigDecimal sumRevenue(
            @Param("status") SaleStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toExclusive") LocalDateTime toExclusive
    );

    @Query("""
    SELECT COUNT(s)
    FROM Sale s
    WHERE s.status = :status
      AND s.createdAt >= :fromDate
      AND s.createdAt < :toExclusive
    """)
    long countSales(
            @Param("status") SaleStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toExclusive") LocalDateTime toExclusive
    );

    @Query("""
    SELECT COALESCE(SUM(s.grossProfit), 0)
    FROM Sale s
    WHERE s.status = :status
      AND s.createdAt >= :fromDate
      AND s.createdAt < :toExclusive
    """)
    BigDecimal sumGrossProfit(
            @Param("status") SaleStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toExclusive") LocalDateTime toExclusive
    );

    @Query(
            value = """
        SELECT s
        FROM Sale s
        JOIN FETCH s.cashier
        ORDER BY s.createdAt DESC
        """,
            countQuery = "SELECT COUNT(s) FROM Sale s"
    )
    Page<Sale> findRecentSales(Pageable pageable);


    @Query("""
    SELECT
        FUNCTION('DATE', s.createdAt),
        COALESCE(SUM(s.totalAmount), 0),
        COUNT(s),
        COALESCE(SUM(s.grossProfit), 0)
    FROM Sale s
    WHERE s.status = :status
      AND s.createdAt >= :fromDate
      AND s.createdAt < :toExclusive
    GROUP BY FUNCTION('DATE', s.createdAt)
    ORDER BY FUNCTION('DATE', s.createdAt)
    """)
    List<Object[]> getDailySalesTrend(
            @Param("status") SaleStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toExclusive") LocalDateTime toExclusive
    );

}