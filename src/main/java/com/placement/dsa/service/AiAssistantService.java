package com.placement.dsa.service;

import com.placement.dsa.dto.chat.*;

import java.util.List;

public interface AiAssistantService {
    AssistantStatusDto getStatus();
    List<ConversationSummaryDto> listConversations(Long userId);
    ConversationDetailDto createConversation(Long userId, CreateConversationRequestDto request);
    ConversationDetailDto getConversation(Long userId, Long conversationId);
    void deleteConversation(Long userId, Long conversationId);
    ConversationDetailDto clearConversation(Long userId, Long conversationId);
    ChatSendResponseDto sendMessage(Long userId, Long conversationId, ChatMessageRequestDto request);
    ChatMessageResponseDto regenerateResponse(Long userId, Long conversationId, Long messageId, ChatMessageRequestDto overrides);
}
