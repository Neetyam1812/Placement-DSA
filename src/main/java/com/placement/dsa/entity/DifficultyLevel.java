package com.placement.dsa.entity;

public enum DifficultyLevel {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    private final String displayName;

    DifficultyLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DifficultyLevel from(String value) {
        if (value == null || value.trim().isEmpty()) {
            return MEDIUM;
        }
        String clean = value.trim().toUpperCase();
        return switch (clean) {
            case "BEGINNER", "EASY" -> EASY;
            case "INTERMEDIATE", "MEDIUM" -> MEDIUM;
            case "ADVANCED", "HARD", "EXPERT" -> HARD;
            default -> {
                if (clean.contains("EASY") || clean.contains("BEGINNER")) yield EASY;
                if (clean.contains("MED") || clean.contains("INTERMEDIATE")) yield MEDIUM;
                if (clean.contains("HARD") || clean.contains("ADVANCED") || clean.contains("EXPERT")) yield HARD;
                yield MEDIUM;
            }
        };
    }

    public static String normalize(String value) {
        DifficultyLevel level = from(value);
        return level != null ? level.getDisplayName() : "Medium";
    }

    public boolean matches(String other) {
        if (other == null) return false;
        return this.displayName.equalsIgnoreCase(other.trim()) || this.name().equalsIgnoreCase(other.trim());
    }
}
