package com.placement.dsa.service.impl;

import com.placement.dsa.dto.GlobalBannerDto;
import com.placement.dsa.dto.PlatformSettingsDto;
import com.placement.dsa.entity.SystemSetting;
import com.placement.dsa.repository.SystemSettingRepository;
import com.placement.dsa.service.SystemSettingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class SystemSettingServiceImpl implements SystemSettingService {

    private static final Set<String> ALLOWED_BANNER_TYPES = Set.of("info", "warning", "success", "danger");

    private final SystemSettingRepository settingRepository;

    public SystemSettingServiceImpl(SystemSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public String getSetting(String key, String defaultValue) {
        if (key == null || key.isBlank()) {
            return defaultValue;
        }
        return settingRepository.findBySettingKey(key.trim())
                .map(SystemSetting::getSettingValue)
                .filter(v -> v != null)
                .orElse(defaultValue);
    }

    @Override
    @Transactional(readOnly = true)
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
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRegistrationEnabled() {
        return getBooleanSetting(KEY_REGISTRATION_ENABLED, true);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEmailVerificationRequired() {
        return getBooleanSetting(KEY_REQUIRE_EMAIL_VERIFICATION, true);
    }

    @Override
    @Transactional(readOnly = true)
    public PlatformSettingsDto getPlatformSettings() {
        return PlatformSettingsDto.builder()
                .registrationEnabled(isRegistrationEnabled())
                .requireEmailVerification(isEmailVerificationRequired())
                .bannerEnabled(getBooleanSetting(KEY_BANNER_ENABLED, false))
                .bannerMessage(getSetting(KEY_BANNER_MESSAGE, ""))
                .bannerType(sanitizeBannerType(getSetting(KEY_BANNER_TYPE, "info")))
                .aiDefaultMode(sanitizeAiMode(getSetting(KEY_AI_DEFAULT_MODE, "auto")))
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
    @Transactional(readOnly = true)
    public GlobalBannerDto getGlobalBanner() {
        boolean enabled = getBooleanSetting(KEY_BANNER_ENABLED, false);
        String message = getSetting(KEY_BANNER_MESSAGE, "");
        String type = sanitizeBannerType(getSetting(KEY_BANNER_TYPE, "info"));
        boolean visible = enabled && message != null && !message.isBlank();
        return new GlobalBannerDto(visible, message != null ? message.trim() : "", type);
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
