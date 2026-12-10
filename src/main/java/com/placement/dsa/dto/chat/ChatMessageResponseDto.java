package com.placement.dsa.dto.chat;

import com.placement.dsa.ai.chat.AssistantSourceDto;

import java.time.LocalDateTime;
import java.util.List;

public record ChatMessageResponseDto(
        Long id,
        String role,
        String content,
        String detectedIntent,
        String detectedIntentLabel,
        String summaryLength,
        Integer chunkCount,
        List<AssistantSourceDto> sources,
        String modelName,
        LocalDateTime createdAt
) {
}
