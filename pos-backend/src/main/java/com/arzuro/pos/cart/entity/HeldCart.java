package com.arzuro.pos.cart.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "held_carts", indexes = {
        @Index(name = "idx_held_cart_owner_updated", columnList = "owner, updated_at")
})
@Getter
@Setter
public class HeldCart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String owner;

    @Column(nullable = false, length = 120)
    private String label;

    @Column(name = "customer_id")
    private Long customerId;

    @Lob
    @Column(name = "items_json", nullable = false)
    private String itemsJson;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = LocalDateTime.now();
    }
}
