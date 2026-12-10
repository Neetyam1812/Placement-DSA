package com.placement.dsa.ai.chat;

public interface AssistantModelClient {
    String getProviderId();
    String getDisplayName();
    String getActiveModelName();
    boolean isConfigured();
    AssistantCompletionResult generate(AssistantCompletionRequest request);
}
