package com.placement.dsa.service.impl;

import com.placement.dsa.dto.GlobalBannerDto;
import com.placement.dsa.dto.PlatformSettingsDto;
import com.placement.dsa.entity.SystemSetting;
import com.placement.dsa.repository.SystemSettingRepository;
import com.placement.dsa.service.SystemSettingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class SystemSettingServiceImpl implements SystemSettingService {

    private static final Set<String> ALLOWED_BANNER_TYPES = Set.of("info", "warning", "success", "danger");

    private final SystemSettingRepository settingRepository;
    @Value("${app.cache.ttl-ms:45000}")
    private long cacheTtlMs = 45_000L;
    private final TtlCache<Map<String, String>> settingsCache = new TtlCache<>(() -> cacheTtlMs);

    public SystemSettingServiceImpl(SystemSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    private Map<String, String> loadSettingsMap() {
        return settingsCache.getOrLoad(() -> {
            List<SystemSetting> all = settingRepository.findAll();
            Map<String, String> map = new HashMap<>(Math.max(16, all.size() * 2));
            for (SystemSetting s : all) {
                if (s.getSettingKey() != null && s.getSettingValue() != null) {
                    map.put(s.getSettingKey().trim(), s.getSettingValue());
                }
            }
            return Collections.unmodifiableMap(map);
        });
    }

    @Override
    public String getSetting(String key, String defaultValue) {
        if (key == null || key.isBlank()) {
            return defaultValue;
        }
        String val = loadSettingsMap().get(key.trim());
        return val != null ? val : defaultValue;
    }

    @Override
    public boolean getBooleanSetting(String key, boolean defaultValue) {
        String raw = getSetting(key, Boolean.toString(defaultValue));
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        return "true".equalsIgnoreCase(raw.trim());
    }

    @Override
    @Transactional
    public void saveSetting(String key, String value, String updatedBy) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Setting key must not be blank.");
        }
        String cleanKey = key.trim();
        SystemSetting setting = settingRepository.findBySettingKey(cleanKey)
                .orElseGet(() -> SystemSetting.builder().settingKey(cleanKey).build());
        setting.setSettingValue(value != null ? value : "");
        setting.setUpdatedBy(updatedBy != null && !updatedBy.isBlank() ? updatedBy.trim() : "admin");
        settingRepository.save(setting);
        settingsCache.invalidate();
    }

    @Override
    public boolean isRegistrationEnabled() {
        return getBooleanSetting(KEY_REGISTRATION_ENABLED, true);
    }

    @Override
    public boolean isEmailVerificationRequired() {
        return getBooleanSetting(KEY_REQUIRE_EMAIL_VERIFICATION, true);
    }

    @Override
    public PlatformSettingsDto getPlatformSettings() {
        Map<String, String> settings = loadSettingsMap();
        return PlatformSettingsDto.builder()
                .registrationEnabled(parseBool(settings.get(KEY_REGISTRATION_ENABLED), true))
                .requireEmailVerification(parseBool(settings.get(KEY_REQUIRE_EMAIL_VERIFICATION), true))
                .bannerEnabled(parseBool(settings.get(KEY_BANNER_ENABLED), false))
                .bannerMessage(settings.getOrDefault(KEY_BANNER_MESSAGE, ""))
                .bannerType(sanitizeBannerType(settings.getOrDefault(KEY_BANNER_TYPE, "info")))
                .aiDefaultMode(sanitizeAiMode(settings.getOrDefault(KEY_AI_DEFAULT_MODE, "auto")))
                .build();
    }

    @Override
    @Transactional
    public void savePlatformSettings(PlatformSettingsDto dto, String adminUsername) {
        if (dto == null) {
            throw new IllegalArgumentException("Platform settings payload is required.");
        }
        String actor = adminUsername != null && !adminUsername.isBlank() ? adminUsername.trim() : "admin";
        String message = dto.getBannerMessage() != null ? dto.getBannerMessage().trim() : "";
        if (message.length() > 500) {
            message = message.substring(0, 500);
        }

        saveSetting(KEY_REGISTRATION_ENABLED, Boolean.toString(dto.isRegistrationEnabled()), actor);
        saveSetting(KEY_REQUIRE_EMAIL_VERIFICATION, Boolean.toString(dto.isRequireEmailVerification()), actor);
        saveSetting(KEY_BANNER_ENABLED, Boolean.toString(dto.isBannerEnabled()), actor);
        saveSetting(KEY_BANNER_MESSAGE, message, actor);
        saveSetting(KEY_BANNER_TYPE, sanitizeBannerType(dto.getBannerType()), actor);
        saveSetting(KEY_AI_DEFAULT_MODE, sanitizeAiMode(dto.getAiDefaultMode()), actor);
    }

    @Override
    public GlobalBannerDto getGlobalBanner() {
        Map<String, String> settings = loadSettingsMap();
        boolean enabled = parseBool(settings.get(KEY_BANNER_ENABLED), false);
        String message = settings.getOrDefault(KEY_BANNER_MESSAGE, "");
        String type = sanitizeBannerType(settings.getOrDefault(KEY_BANNER_TYPE, "info"));
        boolean visible = enabled && message != null && !message.isBlank();
        return new GlobalBannerDto(visible, message != null ? message.trim() : "", type);
    }

    private boolean parseBool(String raw, boolean defaultValue) {
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        return "true".equalsIgnoreCase(raw.trim());
    }

    private String sanitizeBannerType(String raw) {
        if (raw == null) return "info";
        String candidate = raw.trim().toLowerCase();
        return ALLOWED_BANNER_TYPES.contains(candidate) ? candidate : "info";
    }

    private String sanitizeAiMode(String raw) {
        if (raw != null && "fallback".equalsIgnoreCase(raw.trim())) {
            return "fallback";
        }
        return "auto";
    }
}
