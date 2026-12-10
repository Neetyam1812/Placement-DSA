package com.placement.dsa.ai.chat;

public enum DetectedIntent {
    SUMMARIZATION("Smart Summary"),
    SIMPLE_EXPLANATION("Simple Explanation"),
    EXAMPLES_REQUEST("Examples & Walkthrough"),
    FOLLOW_UP("Contextual Follow-Up"),
    WEB_GROUNDED_QA("Web-Grounded Answer"),
    CONCEPT_EXPLANATION("Concept Explanation"),
    GENERAL_QA("AI Assistant");

    private final String displayLabel;

    DetectedIntent(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDisplayLabel() {
        return displayLabel;
    }
}
