package com.placement.dsa.dto.chat;

public record AssistantStatusDto(
        boolean configured,
        String provider,
        String modelName,
        int maxInputChars,
        int chunkThresholdChars
) {
}
