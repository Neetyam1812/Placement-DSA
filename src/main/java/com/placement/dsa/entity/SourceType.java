package com.placement.dsa.entity;

public enum SourceType {
    VERIFIED_PUBLIC_SOURCE("Verified Public Source"),
    COMMUNITY_REPORTED("Community Reported Interview Pattern"),
    AI_GENERATED("AI Generated Practice Question"),
    MANUALLY_CREATED("Manually Created by Educator"),
    IMPORTED("Imported Problem Set"),
    UNKNOWN("Unknown Provenance");

    private final String displayName;

    SourceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static SourceType from(String value) {
        if (value == null || value.trim().isEmpty()) {
            return UNKNOWN;
        }
        String clean = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        for (SourceType type : values()) {
            if (type.name().equalsIgnoreCase(clean)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
