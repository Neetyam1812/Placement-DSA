package com.placement.dsa.dto.chat;

import java.time.LocalDateTime;
import java.util.List;

public record ConversationDetailDto(
        Long id,
        String title,
        String defaultSummaryLength,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<ChatMessageResponseDto> messages
) {
}
