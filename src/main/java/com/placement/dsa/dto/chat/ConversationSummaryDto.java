package com.placement.dsa.dto.chat;

import java.time.LocalDateTime;

public record ConversationSummaryDto(
        Long id,
        String title,
        String defaultSummaryLength,
        int messageCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
