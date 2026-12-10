package com.placement.dsa.controller;

import com.placement.dsa.ai.chat.AssistantException;
import com.placement.dsa.dto.chat.*;
import com.placement.dsa.entity.User;
import com.placement.dsa.exception.ResourceNotFoundException;
import com.placement.dsa.service.AiAssistantService;
import com.placement.dsa.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai/chat")
public class AiChatController {

    private final AiAssistantService assistantService;
    private final UserService userService;

    public AiChatController(AiAssistantService assistantService, UserService userService) {
        this.assistantService = assistantService;
        this.userService = userService;
    }

    @GetMapping("/status")
    public ResponseEntity<AssistantStatusDto> getStatus() {
        return ResponseEntity.ok(assistantService.getStatus());
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationSummaryDto>> listConversations(Principal principal) {
        User user = resolveAuthenticatedUser(principal);
        return ResponseEntity.ok(assistantService.listConversations(user.getId()));
    }

    @PostMapping("/conversations")
    public ResponseEntity<ConversationDetailDto> createConversation(
            Principal principal,
            @RequestBody(required = false) CreateConversationRequestDto request) {
        User user = resolveAuthenticatedUser(principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assistantService.createConversation(user.getId(), request));
    }

    @GetMapping("/conversations/{id}")
    public ResponseEntity<ConversationDetailDto> getConversation(@PathVariable Long id, Principal principal) {
        User user = resolveAuthenticatedUser(principal);
        return ResponseEntity.ok(assistantService.getConversation(user.getId(), id));
    }

    @DeleteMapping("/conversations/{id}")
    public ResponseEntity<Map<String, Object>> deleteConversation(@PathVariable Long id, Principal principal) {
        User user = resolveAuthenticatedUser(principal);
        assistantService.deleteConversation(user.getId(), id);
        return ResponseEntity.ok(Map.of("success", true));
    }

    @DeleteMapping("/conversations/{id}/messages")
    public ResponseEntity<ConversationDetailDto> clearConversation(@PathVariable Long id, Principal principal) {
        User user = resolveAuthenticatedUser(principal);
        return ResponseEntity.ok(assistantService.clearConversation(user.getId(), id));
    }

    @PostMapping("/conversations/{id}/messages")
    public ResponseEntity<ChatSendResponseDto> sendMessage(
            @PathVariable Long id,
            @RequestBody ChatMessageRequestDto request,
            Principal principal) {
        User user = resolveAuthenticatedUser(principal);
        return ResponseEntity.ok(assistantService.sendMessage(user.getId(), id, request));
    }

    @PostMapping("/conversations/{id}/messages/{messageId}/regenerate")
    public ResponseEntity<ChatMessageResponseDto> regenerateMessage(
            @PathVariable Long id,
            @PathVariable Long messageId,
            @RequestBody(required = false) ChatMessageRequestDto overrides,
            Principal principal) {
        User user = resolveAuthenticatedUser(principal);
        return ResponseEntity.ok(assistantService.regenerateResponse(user.getId(), id, messageId, overrides));
    }

    @ExceptionHandler(AssistantException.class)
    public ResponseEntity<Map<String, Object>> handleAssistantException(AssistantException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("errorCode", ex.getErrorKind().name());
        body.put("message", ex.getMessage());
        return ResponseEntity.status(ex.getHttpStatus()).body(body);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("success", false, "message", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("success", false, "message", ex.getMessage()));
    }

    private User resolveAuthenticatedUser(Principal principal) {
        if (principal != null && principal.getName() != null) {
            return userService.findByUsername(principal.getName())
                    .or(() -> userService.findByEmail(principal.getName()))
                    .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
        }
        User current = userService.getCurrentUser();
        if (current == null) {
            throw new IllegalStateException("Authentication required.");
        }
        return current;
    }
}
