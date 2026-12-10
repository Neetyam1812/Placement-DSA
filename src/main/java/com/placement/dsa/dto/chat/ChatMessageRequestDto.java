package com.placement.dsa.dto.chat;

public record ChatMessageRequestDto(
        String content,
        String summaryLength,
        Boolean enableWebSearch,
        String clientRequestId
) {
}
