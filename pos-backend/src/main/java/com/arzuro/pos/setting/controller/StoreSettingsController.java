package com.arzuro.pos.setting.controller;

import com.arzuro.pos.setting.dto.StoreSettingsRequest;
import com.arzuro.pos.setting.entity.StoreSettings;
import com.arzuro.pos.setting.service.StoreSettingsService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings/store")
public class StoreSettingsController {

    private final StoreSettingsService service;

    public StoreSettingsController(StoreSettingsService service) {
        this.service = service;
    }

    @GetMapping
    public StoreSettings getSettings() {
        return service.getSettings();
    }

    @PutMapping
    public StoreSettings updateSettings(
            @Valid @RequestBody StoreSettingsRequest request) {
        return service.updateSettings(request);
    }
}