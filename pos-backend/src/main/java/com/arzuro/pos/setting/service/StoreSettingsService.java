package com.arzuro.pos.setting.service;

import com.arzuro.pos.setting.dto.StoreSettingsRequest;
import com.arzuro.pos.setting.entity.StoreSettings;
import com.arzuro.pos.setting.repository.StoreSettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreSettingsService {

    private static final long STORE_ID = 1L;

    private final StoreSettingsRepository repository;

    public StoreSettingsService(StoreSettingsRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public StoreSettings getSettings() {
        return repository.findById(STORE_ID)
                .orElseGet(() -> repository.save(
                        StoreSettings.createDefault()));
    }

    @Transactional
    public StoreSettings updateSettings(StoreSettingsRequest request) {
        StoreSettings settings = getSettings();

        settings.setStoreName(request.storeName().trim());
        settings.setStorePhone(request.storePhone());
        settings.setStoreAddress(request.storeAddress());
        settings.setCurrency(request.currency());
        settings.setReceiptFooter(request.receiptFooter());
        settings.setTaxEnabled(request.taxEnabled());
        settings.setTaxRate(request.taxRate());
        settings.setDefaultPayment(request.defaultPayment());
        settings.setLowStockThreshold(request.lowStockThreshold());

        return repository.save(settings);
    }
}