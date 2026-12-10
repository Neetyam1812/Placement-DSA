package com.placement.dsa.controller;

import com.placement.dsa.dto.GlobalBannerDto;
import com.placement.dsa.service.SystemSettingService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(assignableTypes = {WebController.class, AdminController.class, AiChatPageController.class})
public class GlobalBannerAdvice {

    private final SystemSettingService systemSettingService;

    public GlobalBannerAdvice(SystemSettingService systemSettingService) {
        this.systemSettingService = systemSettingService;
    }

    @ModelAttribute("globalBanner")
    public GlobalBannerDto globalBanner() {
        try {
            return systemSettingService.getGlobalBanner();
        } catch (Exception e) {
            return new GlobalBannerDto(false, "", "info");
        }
    }
}
