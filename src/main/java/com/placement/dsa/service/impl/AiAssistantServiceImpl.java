package com.placement.dsa.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.dsa.ai.chat.*;
import com.placement.dsa.dto.chat.*;
import com.placement.dsa.entity.AiChatMessage;
import com.placement.dsa.entity.AiConversation;
import com.placement.dsa.entity.User;
import com.placement.dsa.exception.ResourceNotFoundException;
import com.placement.dsa.repository.AiChatMessageRepository;
import com.placement.dsa.repository.AiConversationRepository;
import com.placement.dsa.repository.UserRepository;
import com.placement.dsa.service.AiAssistantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class AiAssistantServiceImpl implements AiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantServiceImpl.class);
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();
    private static final TypeReference<List<AssistantSourceDto>> SOURCE_LIST_TYPE = new TypeReference<>() {};

    public static final int MAX_INPUT_CHARS = 120_000;
    public static final int CHUNK_THRESHOLD_CHARS = 10_000;
    public static final int CHUNK_OVERLAP_CHARS = 400;
    private static final int MAX_HISTORY_TURNS = 16;
    private static final int MAX_HISTORY_CHARS = 24_000;
    private static final long DEDUP_WINDOW_MILLIS = 5_000L;

    private record RecentRequestEntry(ChatSendResponseDto response, long timestampMillis) {}

    private final AiConversationRepository conversationRepository;
    private final AiChatMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final AssistantModelClient modelClient;
    private final TransactionTemplate transactionTemplate;

    private final ConcurrentHashMap<Long, ReentrantLock> conversationLocks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, RecentRequestEntry> recentDedupCache = new ConcurrentHashMap<>();

    public AiAssistantServiceImpl(AiConversationRepository conversationRepository,
                                  AiChatMessageRepository messageRepository,
                                  UserRepository userRepository,
                                  AssistantModelClient modelClient,
                                  TransactionTemplate transactionTemplate) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.modelClient = modelClient;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public AssistantStatusDto getStatus() {
        return new AssistantStatusDto(
                modelClient.isConfigured(),
                modelClient.getDisplayName(),
                modelClient.getActiveModelName(),
                MAX_INPUT_CHARS,
                CHUNK_THRESHOLD_CHARS
        );
    }

    @Override
    public List<ConversationSummaryDto> listConversations(Long userId) {
        requireUserId(userId);
        List<AiConversation> conversations = conversationRepository.findByUserIdOrderByUpdatedAtDescIdDesc(userId);
        if (conversations.isEmpty()) {
            return List.of();
        }
        Map<Long, Integer> countsByConvId = new java.util.HashMap<>();
        for (Object[] row : messageRepository.countMessagesByConversationForUser(userId)) {
            if (row != null && row.length >= 2 && row[0] != null && row[1] != null) {
                countsByConvId.put(((Number) row[0]).longValue(), ((Number) row[1]).intValue());
            }
        }
        List<ConversationSummaryDto> summaries = new ArrayList<>(conversations.size());
        for (AiConversation c : conversations) {
            int msgCount = countsByConvId.getOrDefault(c.getId(), 0);
            summaries.add(toSummaryDto(c, msgCount));
        }
        return summaries;
    }

    @Override
    public ConversationDetailDto createConversation(Long userId, CreateConversationRequestDto request) {
        requireUserId(userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        String title = (request != null && request.title() != null && !request.title().isBlank())
                ? truncateTitle(request.title())
                : "New Conversation";
        SummaryLength length = SummaryLength.fromString(request != null ? request.summaryLength() : null);

        AiConversation saved = transactionTemplate.execute(status -> {
            AiConversation conv = AiConversation.builder()
                    .user(user)
                    .title(title)
                    .defaultSummaryLength(length.name())
                    .build();
            return conversationRepository.save(conv);
        });
        return toDetailDto(saved, List.of());
    }

    @Override
    public ConversationDetailDto getConversation(Long userId, Long conversationId) {
        requireUserId(userId);
        AiConversation conversation = requireOwnedConversation(userId, conversationId);
        List<AiChatMessage> messages = messageRepository.findByConversationIdOrderByCreatedAtAscIdAsc(conversation.getId());
        return toDetailDto(conversation, messages);
    }

    @Override
    public void deleteConversation(Long userId, Long conversationId) {
        requireUserId(userId);
        ReentrantLock lock = lockFor(conversationId);
        lock.lock();
        try {
            transactionTemplate.executeWithoutResult(status -> {
                AiConversation conversation = requireOwnedConversation(userId, conversationId);
                messageRepository.deleteByConversationId(conversation.getId());
                conversationRepository.delete(conversation);
            });
        } finally {
            lock.unlock();
        }
    }

    @Override
    public ConversationDetailDto clearConversation(Long userId, Long conversationId) {
        requireUserId(userId);
        ReentrantLock lock = lockFor(conversationId);
        lock.lock();
        try {
            AiConversation updated = transactionTemplate.execute(status -> {
                AiConversation conversation = requireOwnedConversation(userId, conversationId);
                messageRepository.deleteByConversationId(conversation.getId());
                conversation.setTitle("New Conversation");
                return conversationRepository.save(conversation);
            });
            return toDetailDto(updated, List.of());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public ChatSendResponseDto sendMessage(Long userId, Long conversationId, ChatMessageRequestDto request) {
        requireUserId(userId);
        if (request == null || request.content() == null || request.content().trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a message or paste text to analyze.");
        }
        String trimmedInput = request.content().trim();
        if (trimmedInput.length() > MAX_INPUT_CHARS) {
            throw new IllegalArgumentException("Input exceeds the maximum supported limit of " + MAX_INPUT_CHARS + " characters.");
        }

        String dedupKey = buildDedupKey(userId, conversationId, request.clientRequestId());
        if (dedupKey != null) {
            evictExpiredDedupEntries();
            RecentRequestEntry cached = recentDedupCache.get(dedupKey);
            if (cached != null && (Instant.now().toEpochMilli() - cached.timestampMillis()) < DEDUP_WINDOW_MILLIS) {
                return cached.response();
            }
        }

        ReentrantLock lock = lockFor(conversationId);
        lock.lock();
        try {
            if (dedupKey != null) {
                RecentRequestEntry cached = recentDedupCache.get(dedupKey);
                if (cached != null && (Instant.now().toEpochMilli() - cached.timestampMillis()) < DEDUP_WINDOW_MILLIS) {
                    return cached.response();
                }
            }

            // 1. Load conversation & prior history in a quick read transaction
            record LoadedContext(AiConversation conversation, List<AiChatMessage> priorMessages) {}
            LoadedContext ctx = transactionTemplate.execute(status -> {
                AiConversation conv = requireOwnedConversation(userId, conversationId);
                List<AiChatMessage> msgs = messageRepository.findByConversationIdOrderByCreatedAtAscIdAsc(conv.getId());
                return new LoadedContext(conv, msgs);
            });

            SummaryLength summaryLength = request.summaryLength() != null && !request.summaryLength().isBlank()
                    ? SummaryLength.fromString(request.summaryLength())
                    : SummaryLength.fromString(ctx.conversation().getDefaultSummaryLength());

            boolean hasHistory = !ctx.priorMessages().isEmpty();
            DetectedIntent intent = PromptIntentDetector.detect(trimmedInput, hasHistory, request.enableWebSearch());
            boolean enableWebSearch = PromptIntentDetector.shouldEnableWebSearch(trimmedInput, intent, request.enableWebSearch());
            List<AssistantTurn> boundedHistory = buildBoundedHistory(ctx.priorMessages());

            // 2. Execute live AI call outside DB transaction so connections aren't held during network I/O
            boolean autoWebFallbackAllowed = enableWebSearch && !Boolean.TRUE.equals(request.enableWebSearch());
            GenerationOutcome outcome = executeAiGeneration(
                    trimmedInput, boundedHistory, intent, summaryLength, enableWebSearch, autoWebFallbackAllowed);

            // 3. Persist both user & assistant messages only after AI generation succeeds
            ChatSendResponseDto savedResponse = transactionTemplate.execute(status -> {
                AiConversation conv = requireOwnedConversation(userId, conversationId);
                if ("New Conversation".equals(conv.getTitle()) || conv.getTitle().isBlank()) {
                    conv.setTitle(deriveConversationTitle(trimmedInput, intent));
                }
                conv.setDefaultSummaryLength(summaryLength.name());
                conversationRepository.save(conv);

                AiChatMessage userMsg = AiChatMessage.builder()
                        .conversation(conv)
                        .role("USER")
                        .content(trimmedInput)
                        .detectedIntent(intent.name())
                        .summaryLength(summaryLength.name())
                        .build();
                userMsg = messageRepository.save(userMsg);

                AiChatMessage assistantMsg = AiChatMessage.builder()
                        .conversation(conv)
                        .role("ASSISTANT")
                        .content(outcome.result().text())
                        .detectedIntent(intent.name())
                        .summaryLength(summaryLength.name())
                        .chunkCount(outcome.chunkCount())
                        .sourcesJson(serializeSources(outcome.result().sources()))
                        .modelName(outcome.result().modelName())
                        .build();
                assistantMsg = messageRepository.save(assistantMsg);

                return new ChatSendResponseDto(
                        conv.getId(),
                        conv.getTitle(),
                        toMessageDto(userMsg),
                        toMessageDto(assistantMsg)
                );
            });

            if (dedupKey != null && savedResponse != null) {
                recentDedupCache.put(dedupKey, new RecentRequestEntry(savedResponse, Instant.now().toEpochMilli()));
            }
            return savedResponse;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public ChatMessageResponseDto regenerateResponse(Long userId, Long conversationId, Long messageId, ChatMessageRequestDto overrides) {
        requireUserId(userId);
        ReentrantLock lock = lockFor(conversationId);
        lock.lock();
        try {
            record RegenContext(AiConversation conversation, AiChatMessage targetAssistant, AiChatMessage precedingUser, List<AiChatMessage> historyBeforeUser) {}
            RegenContext ctx = transactionTemplate.execute(status -> {
                AiConversation conv = requireOwnedConversation(userId, conversationId);
                List<AiChatMessage> allMsgs = messageRepository.findByConversationIdOrderByCreatedAtAscIdAsc(conv.getId());
                int targetIdx = -1;
                for (int i = 0; i < allMsgs.size(); i++) {
                    if (allMsgs.get(i).getId().equals(messageId)) {
                        targetIdx = i;
                        break;
                    }
                }
                if (targetIdx < 0) {
                    throw new ResourceNotFoundException("Message not found in conversation.");
                }
                AiChatMessage target = allMsgs.get(targetIdx);
                if (!"ASSISTANT".equalsIgnoreCase(target.getRole())) {
                    throw new IllegalArgumentException("Only assistant responses can be regenerated.");
                }

                AiChatMessage userMsg = null;
                int userIdx = -1;
                for (int i = targetIdx - 1; i >= 0; i--) {
                    if ("USER".equalsIgnoreCase(allMsgs.get(i).getRole())) {
                        userMsg = allMsgs.get(i);
                        userIdx = i;
                        break;
                    }
                }
                if (userMsg == null) {
                    throw new IllegalStateException("No user prompt found prior to this assistant response.");
                }

                List<AiChatMessage> historyBefore = allMsgs.subList(0, userIdx);
                return new RegenContext(conv, target, userMsg, new ArrayList<>(historyBefore));
            });

            String promptContent = ctx.precedingUser().getContent();
            SummaryLength summaryLength = (overrides != null && overrides.summaryLength() != null && !overrides.summaryLength().isBlank())
                    ? SummaryLength.fromString(overrides.summaryLength())
                    : SummaryLength.fromString(ctx.targetAssistant().getSummaryLength());
            Boolean webReq = overrides != null ? overrides.enableWebSearch() : null;
            DetectedIntent intent = PromptIntentDetector.detect(promptContent, !ctx.historyBeforeUser().isEmpty(), webReq);
            boolean enableWebSearch = PromptIntentDetector.shouldEnableWebSearch(promptContent, intent, webReq);

            List<AssistantTurn> history = buildBoundedHistory(ctx.historyBeforeUser());
            boolean autoWebFallbackAllowed = enableWebSearch && !Boolean.TRUE.equals(webReq);
            GenerationOutcome outcome = executeAiGeneration(
                    promptContent, history, intent, summaryLength, enableWebSearch, autoWebFallbackAllowed);

            return transactionTemplate.execute(status -> {
                requireOwnedConversation(userId, conversationId);
                AiChatMessage managed = messageRepository.findByIdAndConversationId(messageId, conversationId)
                        .orElseThrow(() -> new ResourceNotFoundException("Message no longer exists."));
                managed.setContent(outcome.result().text());
                managed.setDetectedIntent(intent.name());
                managed.setSummaryLength(summaryLength.name());
                managed.setChunkCount(outcome.chunkCount());
                managed.setSourcesJson(serializeSources(outcome.result().sources()));
                managed.setModelName(outcome.result().modelName());
                managed = messageRepository.save(managed);
                return toMessageDto(managed);
            });
        } finally {
            lock.unlock();
        }
    }

    private record GenerationOutcome(AssistantCompletionResult result, Integer chunkCount) {}

    private GenerationOutcome executeAiGeneration(String userInput,
                                                  List<AssistantTurn> history,
                                                  DetectedIntent intent,
                                                  SummaryLength summaryLength,
                                                  boolean enableWebSearch,
                                                  boolean autoWebFallbackAllowed) {
        if (userInput.length() > CHUNK_THRESHOLD_CHARS) {
            List<String> chunks = TextChunker.chunkText(userInput, CHUNK_THRESHOLD_CHARS, CHUNK_OVERLAP_CHARS);
            if (chunks.size() > 1) {
                log.info("Executing hierarchical {}-chunk summarization/analysis for input length {} chars.",
                        chunks.size(), userInput.length());
                String extractSystem = AssistantPromptBuilder.buildSystemInstruction(
                        DetectedIntent.SUMMARIZATION, summaryLength, false);
                List<String> chunkNotes = new ArrayList<>(chunks.size());
                String lastModelName = modelClient.getActiveModelName();

                for (int i = 0; i < chunks.size(); i++) {
                    String chunkPrompt = AssistantPromptBuilder.buildChunkExtractionPrompt(
                            chunks.get(i), i + 1, chunks.size());
                    AssistantCompletionResult chunkResult = modelClient.generate(
                            new AssistantCompletionRequest(
                                    List.of(),
                                    extractSystem,
                                    chunkPrompt,
                                    false,
                                    0.15,
                                    2048
                            )
                    );
                    chunkNotes.add(chunkResult.text());
                    lastModelName = chunkResult.modelName();
                }

                String prefixPreview = extractPromptPrefix(userInput);
                String synthSystem = AssistantPromptBuilder.buildSystemInstruction(
                        DetectedIntent.SUMMARIZATION, summaryLength, false);
                String synthPrompt = AssistantPromptBuilder.buildChunkSynthesisPrompt(
                        chunkNotes, prefixPreview, summaryLength);

                AssistantCompletionResult synthesized = modelClient.generate(
                        new AssistantCompletionRequest(
                                history,
                                synthSystem,
                                synthPrompt,
                                false,
                                0.20,
                                4096
                        )
                );
                String effectiveModel = synthesized.modelName() != null ? synthesized.modelName() : lastModelName;
                return new GenerationOutcome(
                        new AssistantCompletionResult(synthesized.text(), effectiveModel, synthesized.sources()),
                        chunks.size()
                );
            }
        }

        double temperature = (intent == DetectedIntent.SUMMARIZATION || intent == DetectedIntent.WEB_GROUNDED_QA)
                ? 0.20
                : 0.35;
        String systemInstruction = AssistantPromptBuilder.buildSystemInstruction(intent, summaryLength, enableWebSearch);
        String framedPrompt = AssistantPromptBuilder.buildUserPrompt(userInput, intent, summaryLength, !history.isEmpty());

        try {
            AssistantCompletionResult result = modelClient.generate(
                    new AssistantCompletionRequest(
                            history,
                            systemInstruction,
                            framedPrompt,
                            enableWebSearch,
                            temperature,
                            4096
                    )
            );
            return new GenerationOutcome(result, null);
        } catch (AssistantException ex) {
            if (enableWebSearch && autoWebFallbackAllowed
                    && (ex.getErrorKind() == AssistantException.ErrorKind.RATE_LIMITED
                    || ex.getErrorKind() == AssistantException.ErrorKind.BAD_REQUEST)) {
                log.warn("Auto Google Search grounding unavailable ({}); retrying response without external web search.",
                        ex.getErrorKind());
                String noSearchSystem = AssistantPromptBuilder.buildSystemInstruction(intent, summaryLength, false)
                        + "\nNOTE: Live web search grounding is currently unavailable; if the query depends on real-time or post-knowledge-cutoff facts you cannot verify, explicitly state that you cannot access live web search right now.";
                AssistantCompletionResult fallbackResult = modelClient.generate(
                        new AssistantCompletionRequest(
                                history,
                                noSearchSystem,
                                framedPrompt,
                                false,
                                temperature,
                                4096
                        )
                );
                return new GenerationOutcome(fallbackResult, null);
            }
            throw ex;
        }
    }

    private String extractPromptPrefix(String userInput) {
        if (userInput == null) return "";
        int newline = userInput.indexOf('\n');
        if (newline > 0 && newline <= 140) {
            return userInput.substring(0, newline).trim();
        }
        return "";
    }

    private List<AssistantTurn> buildBoundedHistory(List<AiChatMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return List.of();
        }
        List<AssistantTurn> reversed = new ArrayList<>();
        int totalChars = 0;
        for (int i = messages.size() - 1; i >= 0 && reversed.size() < MAX_HISTORY_TURNS; i--) {
            AiChatMessage m = messages.get(i);
            if (m.getContent() == null || m.getContent().isBlank()) {
                continue;
            }
            String text = m.getContent();
            if (text.length() > 6000) {
                text = text.substring(0, 6000) + "\n...[earlier long text truncated in memory window]";
            }
            if (totalChars + text.length() > MAX_HISTORY_CHARS && !reversed.isEmpty()) {
                break;
            }
            reversed.add(new AssistantTurn(m.getRole(), text));
            totalChars += text.length();
        }
        Collections.reverse(reversed);
        return reversed;
    }

    private AiConversation requireOwnedConversation(Long userId, Long conversationId) {
        if (conversationId == null) {
            throw new IllegalArgumentException("Conversation ID is required.");
        }
        return conversationRepository.findByIdAndUserId(conversationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found."));
    }

    private void requireUserId(Long userId) {
        if (userId == null) {
            throw new IllegalStateException("Authenticated user is required.");
        }
    }

    private ReentrantLock lockFor(Long conversationId) {
        return conversationLocks.computeIfAbsent(conversationId != null ? conversationId : -1L, k -> new ReentrantLock());
    }

    private String deriveConversationTitle(String rawInput, DetectedIntent intent) {
        String singleLine = rawInput.replaceAll("\\s+", " ").trim();
        if (singleLine.isEmpty()) {
            return "New Conversation";
        }
        String prefix = intent == DetectedIntent.SUMMARIZATION ? "Summary: " : "";
        int maxBase = 58 - prefix.length();
        String base = singleLine.length() > maxBase ? singleLine.substring(0, maxBase).trim() + "..." : singleLine;
        return truncateTitle(prefix + base);
    }

    private String truncateTitle(String title) {
        String clean = title.replaceAll("[\\r\\n]+", " ").trim();
        return clean.length() > 180 ? clean.substring(0, 177) + "..." : clean;
    }

    private String serializeSources(List<AssistantSourceDto> sources) {
        if (sources == null || sources.isEmpty()) {
            return null;
        }
        try {
            return JSON_MAPPER.writeValueAsString(sources);
        } catch (Exception e) {
            log.warn("Unable to serialize assistant sources: {}", e.getMessage());
            return null;
        }
    }

    private List<AssistantSourceDto> deserializeSources(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return JSON_MAPPER.readValue(json, SOURCE_LIST_TYPE);
        } catch (Exception e) {
            return List.of();
        }
    }

    private ConversationSummaryDto toSummaryDto(AiConversation conv, int messageCount) {
        return new ConversationSummaryDto(
                conv.getId(),
                conv.getTitle(),
                conv.getDefaultSummaryLength(),
                messageCount,
                conv.getCreatedAt(),
                conv.getUpdatedAt()
        );
    }

    private ConversationDetailDto toDetailDto(AiConversation conv, List<AiChatMessage> messages) {
        List<ChatMessageResponseDto> msgDtos = new ArrayList<>(messages.size());
        for (AiChatMessage m : messages) {
            msgDtos.add(toMessageDto(m));
        }
        return new ConversationDetailDto(
                conv.getId(),
                conv.getTitle(),
                conv.getDefaultSummaryLength(),
                conv.getCreatedAt(),
                conv.getUpdatedAt(),
                msgDtos
        );
    }

    private ChatMessageResponseDto toMessageDto(AiChatMessage msg) {
        String intentLabel = null;
        if (msg.getDetectedIntent() != null) {
            try {
                intentLabel = DetectedIntent.valueOf(msg.getDetectedIntent()).getDisplayLabel();
            } catch (IllegalArgumentException ignored) {
                intentLabel = msg.getDetectedIntent();
            }
        }
        return new ChatMessageResponseDto(
                msg.getId(),
                msg.getRole(),
                msg.getContent(),
                msg.getDetectedIntent(),
                intentLabel,
                msg.getSummaryLength(),
                msg.getChunkCount(),
                deserializeSources(msg.getSourcesJson()),
                msg.getModelName(),
                msg.getCreatedAt()
        );
    }

    private String buildDedupKey(Long userId, Long conversationId, String clientRequestId) {
        if (clientRequestId == null || clientRequestId.isBlank()) {
            return null;
        }
        return userId + ":" + conversationId + ":" + clientRequestId.trim();
    }

    private void evictExpiredDedupEntries() {
        long cutoff = Instant.now().toEpochMilli() - (DEDUP_WINDOW_MILLIS * 4);
        recentDedupCache.entrySet().removeIf(e -> e.getValue().timestampMillis() < cutoff);
    }
}
