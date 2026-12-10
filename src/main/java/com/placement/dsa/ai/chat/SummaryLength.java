package com.placement.dsa.ai.chat;

import java.util.Locale;

public enum SummaryLength {
    VERY_SHORT("Very Short", "Keep each section ultra-concise: 1-2 crisp sentences for summaries, 3-4 brief bullets for key points, and a 2-sentence simple explanation."),
    SHORT("Short", "Keep summaries compact (2-4 sentences each) and list 4-6 concise key points while preserving every critical fact."),
    MEDIUM("Medium", "Provide a balanced, well-structured response: a 2-3 sentence Short Summary, 1-2 paragraphs Detailed Summary, 5-8 key points, main ideas, keywords, conclusion, and clear explanation."),
    DETAILED("Detailed", "Provide an exhaustive, thorough breakdown: preserve all nuance, technical specifics, steps, metrics, edge cases, and examples across all 7 sections without inventing anything.");

    private final String label;
    private final String promptGuidance;

    SummaryLength(String label, String promptGuidance) {
        this.label = label;
        this.promptGuidance = promptGuidance;
    }

    public String getLabel() {
        return label;
    }

    public String getPromptGuidance() {
        return promptGuidance;
    }

    public static SummaryLength fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return MEDIUM;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        for (SummaryLength value : values()) {
            if (value.name().equals(normalized)) {
                return value;
            }
        }
        return MEDIUM;
    }
}
