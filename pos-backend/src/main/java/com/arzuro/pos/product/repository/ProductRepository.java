package com.arzuro.pos.product.repository;

import com.arzuro.pos.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,Long> {
    boolean existsByBarcode(String barcode);
    Optional<Product> findByBarcode(String barcode);
}
