package com.arzuro.pos.product.repository;

import com.arzuro.pos.product.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long> {
    boolean existsByBarcode(String barcode);
    Optional<Product> findByBarcode(String barcode);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
    @Query("""
    SELECT p FROM Product p
    WHERE p.stockQuantity <= p.minimumStockQuantity
    ORDER BY p.stockQuantity ASC, p.name ASC
    """)
    List<Product> findLowStockProducts();
}
