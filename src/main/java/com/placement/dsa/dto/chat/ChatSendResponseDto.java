package com.placement.dsa.dto.chat;

public record ChatSendResponseDto(
        Long conversationId,
        String conversationTitle,
        ChatMessageResponseDto userMessage,
        ChatMessageResponseDto assistantMessage
) {
}
