package com.placement.dsa.ai.chat;

import java.util.Locale;
import java.util.regex.Pattern;

public final class PromptIntentDetector {

    private static final Pattern SUMMARY_TRIGGER = Pattern.compile(
            "\\b(summarize|summarise|summary|tl;?dr|key points|main ideas|chapter summary|condense|takeaways|bullet summary)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern SIMPLE_TRIGGER = Pattern.compile(
            "\\b(simple english|simplify|simpler|easy words|plain language|eli5|like i.?m 5|like i am 5|for beginners|beginner friendly|easier version)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern EXAMPLES_TRIGGER = Pattern.compile(
            "\\b(example|examples|for instance|show me how|sample code|use case|use cases|real[- ]world)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern FOLLOW_UP_TRIGGER = Pattern.compile(
            "^(what are the|why|how|can you|could you|tell me more|elaborate|advantages|disadvantages|pros and cons|summarize your previous|summarize above|what about|its |their |they |it |those |these )",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern CURRENT_EXTERNAL_TRIGGER = Pattern.compile(
            "\\b(latest|current|today|yesterday|recent|recently|news|release|version|2025|2026|2027|price|market|statistics|who won|official documentation|link|source)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern EXPLANATION_TRIGGER = Pattern.compile(
            "\\b(explain|what is|what are|how does|how do|define|definition|difference between|compare|meaning of|concept of)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private PromptIntentDetector() {
    }

    public static DetectedIntent detect(String input, boolean hasHistory, Boolean webSearchRequested) {
        if (input == null || input.isBlank()) {
            return DetectedIntent.GENERAL_QA;
        }
        String trimmed = input.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);

        // 1. User explicitly asks to simplify provided text or concept
        if (SIMPLE_TRIGGER.matcher(lower).find()) {
            return DetectedIntent.SIMPLE_EXPLANATION;
        }

        // 2. Conversational follow-up on previous answer (unless user pasted a giant new document)
        if (hasHistory && trimmed.length() < 450 && (lower.contains("previous answer")
                || lower.contains("last answer")
                || lower.contains("your answer")
                || FOLLOW_UP_TRIGGER.matcher(lower).find())) {
            return DetectedIntent.FOLLOW_UP;
        }

        // 3. Explicit summary command or long pasted article / notes / chapter
        long newlineCount = trimmed.chars().filter(c -> c == '\n').count();
        boolean isLongPassage = trimmed.length() >= 550 || newlineCount >= 4;
        if (SUMMARY_TRIGGER.matcher(lower).find()) {
            if (hasHistory && lower.contains("previous") && trimmed.length() < 120) {
                return DetectedIntent.FOLLOW_UP;
            }
            return DetectedIntent.SUMMARIZATION;
        }
        if (isLongPassage && !trimmed.endsWith("?")) {
            return DetectedIntent.SUMMARIZATION;
        }
        if (trimmed.length() >= 900) {
            return DetectedIntent.SUMMARIZATION;
        }

        // 4. Explicit examples request
        if (EXAMPLES_TRIGGER.matcher(lower).find()) {
            return DetectedIntent.EXAMPLES_REQUEST;
        }

        // 5. External / current info query or explicit web grounding toggle
        if (Boolean.TRUE.equals(webSearchRequested) || CURRENT_EXTERNAL_TRIGGER.matcher(lower).find()) {
            return DetectedIntent.WEB_GROUNDED_QA;
        }

        // 6. Concept explanation
        if (EXPLANATION_TRIGGER.matcher(lower).find()) {
            return DetectedIntent.CONCEPT_EXPLANATION;
        }

        if (hasHistory && trimmed.length() < 180) {
            return DetectedIntent.FOLLOW_UP;
        }

        return DetectedIntent.GENERAL_QA;
    }

    public static boolean shouldEnableWebSearch(String input, DetectedIntent intent, Boolean webSearchRequested) {
        if (Boolean.FALSE.equals(webSearchRequested)) {
            return false;
        }
        // Do not dilute self-contained pasted documents with external web search unless user explicitly asked
        if (intent == DetectedIntent.SUMMARIZATION && !Boolean.TRUE.equals(webSearchRequested)) {
            return false;
        }
        if (Boolean.TRUE.equals(webSearchRequested)) {
            return true;
        }
        return intent == DetectedIntent.WEB_GROUNDED_QA
                || (input != null && CURRENT_EXTERNAL_TRIGGER.matcher(input).find());
    }
}
