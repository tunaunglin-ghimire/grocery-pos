package com.arzuro.pos.setting.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "store_settings")
@Setter
@Getter
public class StoreSettings {

    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String storeName;

    @Column(length = 30)
    private String storePhone;

    @Column(length = 255)
    private String storeAddress;

    @Column(nullable = false, length = 3)
    private String currency = "MMK";

    @Column(length = 250)
    private String receiptFooter;

    @Column(nullable = false)
    private boolean taxEnabled = false;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal taxRate = BigDecimal.ZERO;

    @Column(nullable = false, length = 30)
    private String defaultPayment = "CASH";

    @Column(nullable = false)
    private int lowStockThreshold = 5;

    protected StoreSettings() {
    }

    public static StoreSettings createDefault() {
        StoreSettings settings = new StoreSettings();
        settings.id = 1L;
        settings.storeName = "My Grocery Store";
        settings.currency = "MMK";
        settings.receiptFooter = "Thank you for shopping with us!";
        settings.taxEnabled = false;
        settings.taxRate = BigDecimal.ZERO;
        settings.defaultPayment = "CASH";
        settings.lowStockThreshold = 5;
        return settings;
    }

}
