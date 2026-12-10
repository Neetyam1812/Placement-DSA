package com.placement.dsa.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformSettingsDto {

    @Builder.Default
    private boolean registrationEnabled = true;

    @Builder.Default
    private boolean requireEmailVerification = true;

    @Builder.Default
    private boolean bannerEnabled = false;

    @Size(max = 500, message = "Announcement banner message must be at most 500 characters.")
    @Builder.Default
    private String bannerMessage = "";

    @Builder.Default
    private String bannerType = "info";

    @Builder.Default
    private String aiDefaultMode = "auto";
}
