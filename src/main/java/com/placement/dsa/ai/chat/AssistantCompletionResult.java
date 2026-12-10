package com.placement.dsa.ai.chat;

import java.util.List;

public record AssistantCompletionResult(
        String text,
        String modelName,
        List<AssistantSourceDto> sources
) {
}
