package com.placement.dsa.dto.chat;

public record CreateConversationRequestDto(
        String title,
        String summaryLength
) {
}
