package com.placement.dsa.ai.chat;

import java.util.List;

public record AssistantCompletionRequest(
        List<AssistantTurn> history,
        String systemInstruction,
        String userMessage,
        boolean enableGoogleSearch,
        double temperature,
        int maxOutputTokens
) {
}
