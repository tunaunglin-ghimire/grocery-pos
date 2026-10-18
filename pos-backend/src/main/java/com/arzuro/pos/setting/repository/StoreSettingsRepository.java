package com.arzuro.pos.setting.repository;

import com.arzuro.pos.setting.entity.StoreSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreSettingsRepository
        extends JpaRepository<StoreSettings, Long> {
}