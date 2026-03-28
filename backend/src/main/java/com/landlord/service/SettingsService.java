package com.landlord.service;

import com.landlord.entity.SystemSettings;
import com.landlord.repository.SystemSettingsRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class SettingsService {
    private final SystemSettingsRepository repo;

    public SettingsService(SystemSettingsRepository repo) {
        this.repo = repo;
    }

    public SystemSettings get() {
        return repo.findById(1L).orElse(new SystemSettings());
    }

    public SystemSettings save(Map<String, Object> body) {
        SystemSettings s = repo.findById(1L).orElse(new SystemSettings());
        if (body.containsKey("waterPrice")) s.setWaterPrice(new BigDecimal(body.get("waterPrice").toString()));
        if (body.containsKey("elecPrice")) s.setElecPrice(new BigDecimal(body.get("elecPrice").toString()));
        return repo.save(s);
    }
}
