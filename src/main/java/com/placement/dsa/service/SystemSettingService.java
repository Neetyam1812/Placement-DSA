package com.placement.dsa.service;

import com.placement.dsa.dto.GlobalBannerDto;
import com.placement.dsa.dto.PlatformSettingsDto;

public interface SystemSettingService {

    String KEY_REGISTRATION_ENABLED = "registration.enabled";
    String KEY_REQUIRE_EMAIL_VERIFICATION = "auth.requireEmailVerification";
    String KEY_BANNER_ENABLED = "banner.enabled";
    String KEY_BANNER_MESSAGE = "banner.message";
    String KEY_BANNER_TYPE = "banner.type";
    String KEY_AI_DEFAULT_MODE = "ai.defaultMode";

    String getSetting(String key, String defaultValue);

    boolean getBooleanSetting(String key, boolean defaultValue);

    void saveSetting(String key, String value, String updatedBy);

    boolean isRegistrationEnabled();

    boolean isEmailVerificationRequired();

    PlatformSettingsDto getPlatformSettings();

    void savePlatformSettings(PlatformSettingsDto dto, String adminUsername);

    GlobalBannerDto getGlobalBanner();
}
