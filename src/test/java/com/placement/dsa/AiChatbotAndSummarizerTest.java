package com.placement.dsa;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.dsa.ai.chat.*;
import com.placement.dsa.dto.UserRegistrationDto;
import com.placement.dsa.entity.User;
import com.placement.dsa.repository.AiChatMessageRepository;
import com.placement.dsa.repository.AiConversationRepository;
import com.placement.dsa.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AiChatbotAndSummarizerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private AiConversationRepository conversationRepository;

    @Autowired
    private AiChatMessageRepository messageRepository;

    @MockitoSpyBean
    private AssistantModelClient modelClient;

    @BeforeEach
    void resetModelSpy() {
        reset(modelClient);
        doReturn(true).when(modelClient).isConfigured();
        doReturn("gemini-3.5-flash-lite").when(modelClient).getActiveModelName();
        doReturn("Google Gemini (gemini-3.5-flash-lite)").when(modelClient).getDisplayName();
    }

    private Long createConversationForCurrentMockUser(String summaryLength) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("summaryLength", summaryLength));
        MvcResult res = mockMvc.perform(post("/api/ai/chat/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Test 1, 2, 3, 4: Short/long/technical summaries & educational explanations preserve meaning and 7 sections")
    void testSummarizationAndEducationalExplanations() throws Exception {
        // Page renders cleanly
        mockMvc.perform(get("/ai-assistant"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("AI Chatbot &amp; Smart Summarizer")));

        String structuredSummary = """
                ## 1. Short Summary
                B-Trees keep balanced disk pages to minimize disk reads during indexing.

                ## 2. Detailed Summary
                Database storage engines organize keys in B+Trees with high fanout and O(log n) lookup depth.

                ## 3. Important Key Points
                - Balanced height preserves logarithmic search time.
                - High branching factor matches OS disk block sizes.

                ## 4. Main Ideas
                - Minimize disk I/O operations.

                ## 5. Important Keywords
                - **B+Tree**, **Fanout**, **Page I/O**

                ## 6. Conclusion
                B+Trees remain foundational for relational database indexes.

                ## 7. Easy-to-Understand Explanation
                Think of a B+Tree like a multi-level library catalog that reaches any book in 3-4 hops.
                """;

        doAnswer(inv -> {
            AssistantCompletionRequest req = inv.getArgument(0);
            if (req.userMessage().contains("Explain Machine Learning")) {
                return new AssistantCompletionResult(
                        "## Machine Learning Explained\nMachine Learning learns patterns from data instead of fixed rules.",
                        "gemini-4-hydrogen",
                        List.of()
                );
            }
            return new AssistantCompletionResult(structuredSummary, "gemini-4-hydrogen", List.of());
        }).when(modelClient).generate(any(AssistantCompletionRequest.class));

        // Test 1: Short paragraph summarization (SHORT)
        Long convId = createConversationForCurrentMockUser("SHORT");
        String shortParagraph = "Summarize this paragraph: Relational databases use B+Tree indexes to keep keys sorted across disk blocks, enabling range queries and O(log n) lookups while keeping tree height low.";
        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", convId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "content", shortParagraph,
                                "summaryLength", "SHORT"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assistantMessage.detectedIntent").value("SUMMARIZATION"))
                .andExpect(jsonPath("$.assistantMessage.summaryLength").value("SHORT"))
                .andExpect(jsonPath("$.assistantMessage.content").value(org.hamcrest.Matchers.containsString("## 1. Short Summary")))
                .andExpect(jsonPath("$.assistantMessage.content").value(org.hamcrest.Matchers.containsString("## 7. Easy-to-Understand Explanation")));

        // Test 2 & Test 4: Long technical article summarization (DETAILED)
        String longTechArticle = ("Raft divides consensus into leader election, log replication, and safety invariants. "
                + "A leader handles all client requests and replicates log entries across a majority quorum of N/2 + 1 nodes. "
                + "Terms act as a logical clock so stale leaders step down immediately upon discovering a higher term.\n\n")
                .repeat(4);
        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", convId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "content", longTechArticle,
                                "summaryLength", "DETAILED"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assistantMessage.detectedIntent").value("SUMMARIZATION"))
                .andExpect(jsonPath("$.assistantMessage.summaryLength").value("DETAILED"));

        // Test 3: Educational topic explanation
        Long eduConvId = createConversationForCurrentMockUser("MEDIUM");
        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", eduConvId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "content", "Explain Machine Learning"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assistantMessage.detectedIntent").value("CONCEPT_EXPLANATION"))
                .andExpect(jsonPath("$.assistantMessage.content").value(org.hamcrest.Matchers.containsString("Machine Learning Explained")));

        ArgumentCaptor<AssistantCompletionRequest> captor = ArgumentCaptor.forClass(AssistantCompletionRequest.class);
        verify(modelClient, times(3)).generate(captor.capture());
        assertThat(captor.getAllValues().get(1).systemInstruction()).contains("Never generate fake information");
        assertThat(captor.getAllValues().get(1).userMessage()).contains("Raft divides consensus");
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Test 5 & Test 6: Follow-up questions keep context and conversation history supports regenerate, clear, and delete")
    void testFollowUpContextAndConversationLifecycle() throws Exception {
        doAnswer(inv -> {
            AssistantCompletionRequest req = inv.getArgument(0);
            if (req.history().isEmpty()) {
                return new AssistantCompletionResult(
                        "Microservices decompose applications into independently deployable bounded services.",
                        "gemini-4-hydrogen",
                        List.of()
                );
            }
            return new AssistantCompletionResult(
                    "Advantages include independent scaling, fault isolation, and smaller team ownership.",
                    "gemini-4-hydrogen",
                    List.of(new AssistantSourceDto("Microservices Guide", "https://microservices.io"))
            );
        }).when(modelClient).generate(any(AssistantCompletionRequest.class));

        Long convId = createConversationForCurrentMockUser("MEDIUM");

        // Turn 1
        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", convId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("content", "Explain Microservices architecture"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationTitle").value("Explain Microservices architecture"));

        // Turn 2: Follow-up question
        MvcResult turn2 = mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", convId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("content", "What are the advantages?"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assistantMessage.detectedIntent").value("FOLLOW_UP"))
                .andExpect(jsonPath("$.assistantMessage.sources[0].url").value("https://microservices.io"))
                .andReturn();

        Long secondAssistantMsgId = objectMapper.readTree(turn2.getResponse().getContentAsString())
                .path("assistantMessage").path("id").asLong();

        ArgumentCaptor<AssistantCompletionRequest> captor = ArgumentCaptor.forClass(AssistantCompletionRequest.class);
        verify(modelClient, times(2)).generate(captor.capture());
        List<AssistantTurn> historyPassed = captor.getAllValues().get(1).history();
        assertThat(historyPassed).hasSize(2);
        assertThat(historyPassed.get(0).role()).isEqualTo("USER");
        assertThat(historyPassed.get(1).role()).isEqualTo("ASSISTANT");

        // List & Read history
        mockMvc.perform(get("/api/ai/chat/conversations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + convId + ")]").exists());

        mockMvc.perform(get("/api/ai/chat/conversations/{id}", convId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages.length()").value(4));

        // Regenerate assistant response cleanly
        doReturn(new AssistantCompletionResult(
                "Regenerated answer: Independent scaling and fault isolation.",
                "gemini-4-hydrogen",
                List.of()
        )).when(modelClient).generate(any(AssistantCompletionRequest.class));

        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages/{msgId}/regenerate", convId, secondAssistantMsgId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Regenerated answer: Independent scaling and fault isolation."));

        // Clear messages
        mockMvc.perform(delete("/api/ai/chat/conversations/{id}/messages", convId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages.length()").value(0));

        // Delete conversation
        mockMvc.perform(delete("/api/ai/chat/conversations/{id}", convId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/ai/chat/conversations/{id}", convId))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Test 7, 8, 9: Empty input, invalid API key, and network errors return honest HTTP errors without orphan DB rows")
    void testValidationAndErrorPropagationWithoutOrphanMessages() throws Exception {
        Long convId = createConversationForCurrentMockUser("MEDIUM");

        // Test 7: Empty input
        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", convId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
        verify(modelClient, never()).generate(any());

        // Test 8: Invalid API key
        doThrow(new AssistantException(AssistantException.ErrorKind.INVALID_API_KEY,
                "Gemini API key is invalid or unauthorized."))
                .when(modelClient).generate(any());

        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", convId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Summarize distributed caching\"}"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("INVALID_API_KEY"));

        // Test 9: Internet connection failure
        doThrow(new AssistantException(AssistantException.ErrorKind.NETWORK_ERROR,
                "Unable to reach Google Gemini AI service."))
                .when(modelClient).generate(any());

        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", convId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Explain CAP theorem\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("NETWORK_ERROR"));

        // Neither failed request polluted message history
        mockMvc.perform(get("/api/ai/chat/conversations/{id}", convId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages.length()").value(0));

        // Auto grounding falls back gracefully without search tool when search quota returns 429,
        // whereas explicit Search Web surfaces 429 cleanly
        reset(modelClient);
        doReturn(true).when(modelClient).isConfigured();
        doReturn("gemini-3.5-flash-lite").when(modelClient).getActiveModelName();
        doReturn("Google Gemini (gemini-3.5-flash-lite)").when(modelClient).getDisplayName();
        doAnswer(inv -> {
            AssistantCompletionRequest req = inv.getArgument(0);
            if (req.enableGoogleSearch()) {
                throw new AssistantException(AssistantException.ErrorKind.RATE_LIMITED, "Search quota exhausted");
            }
            return new AssistantCompletionResult("Verified answer without live search.", "gemini-3.5-flash-lite", List.of());
        }).when(modelClient).generate(any());

        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", convId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"What are the latest Java LTS features?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assistantMessage.content").value("Verified answer without live search."));

        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", convId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"What are the latest Java LTS features?\", \"enableWebSearch\": true}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.errorCode").value("RATE_LIMITED"));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    @DisplayName("Test 10 & Test 11: Very lengthy text uses hierarchical chunking and concurrent requests succeed cleanly")
    void testHierarchicalChunkingAndConcurrentRequests() throws Exception {
        doAnswer(inv -> {
            AssistantCompletionRequest req = inv.getArgument(0);
            if (req.userMessage().contains("This is Chunk ")) {
                return new AssistantCompletionResult("Verified chunk facts preserved.", "gemini-4-hydrogen", List.of());
            }
            return new AssistantCompletionResult("## 1. Short Summary\nSynthesized across all chunks faithfully.", "gemini-4-hydrogen", List.of());
        }).when(modelClient).generate(any());

        // Test 10: Very lengthy text (> 25,000 chars => 3 hierarchical chunks + 1 synthesis = 4 calls)
        Long longConvId = createConversationForCurrentMockUser("DETAILED");
        String veryLongDoc = ("Section note: Dynamic programming breaks overlapping subproblems into memoized states to reduce exponential complexity to polynomial time. "
                + "Top-down recursion with memoization and bottom-up tabulation maintain identical recurrence invariants.\n\n")
                .repeat(110);
        assertThat(veryLongDoc.length()).isGreaterThan(22_000);

        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", longConvId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "content", veryLongDoc,
                                "summaryLength", "DETAILED"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assistantMessage.chunkCount").value(org.hamcrest.Matchers.greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.assistantMessage.content").value(org.hamcrest.Matchers.containsString("Synthesized across all chunks")));

        // Test 11: Multiple simultaneous requests across conversations / serialized cleanly on same user
        Long concurrentConvId = createConversationForCurrentMockUser("SHORT");
        ExecutorService pool = Executors.newFixedThreadPool(3);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            futures.add(pool.submit(() -> {
                startGate.await(5, TimeUnit.SECONDS);
                return mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", concurrentConvId)
                                .with(user("student").roles("STUDENT"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(Map.of(
                                        "content", "Explain graph traversal #" + idx
                                ))))
                        .andReturn().getResponse().getStatus();
            }));
        }
        startGate.countDown();
        for (Future<Integer> f : futures) {
            assertThat(f.get(15, TimeUnit.SECONDS)).isEqualTo(200);
        }
        pool.shutdown();

        MvcResult after = mockMvc.perform(get("/api/ai/chat/conversations/{id}", concurrentConvId))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode msgs = objectMapper.readTree(after.getResponse().getContentAsString()).get("messages");
        assertThat(msgs).hasSize(6); // 3 user + 3 assistant messages, zero dropped turns
    }

    @Test
    @DisplayName("Test 12: Auth enforcement, strict user-specific conversation privacy, and student delete cleanup")
    void testAuthenticationAndCrossUserPrivacyAndCleanup() throws Exception {
        // Anonymous user cannot access /ai-assistant or API
        mockMvc.perform(get("/ai-assistant"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/api/ai/chat/conversations"))
                .andExpect(status().is3xxRedirection());

        User owner = userService.registerUser(UserRegistrationDto.builder()
                .fullName("Chat Owner")
                .username("chat_owner_a")
                .email("chat_owner_a@test.edu")
                .password("Password123!")
                .confirmPassword("Password123!")
                .build());
        userService.manualVerifyUser(owner.getId());

        User intruder = userService.registerUser(UserRegistrationDto.builder()
                .fullName("Chat Intruder")
                .username("chat_intruder_b")
                .email("chat_intruder_b@test.edu")
                .password("Password123!")
                .confirmPassword("Password123!")
                .build());
        userService.manualVerifyUser(intruder.getId());

        doReturn(new AssistantCompletionResult("Private summary reply.", "gemini-4-hydrogen", List.of()))
                .when(modelClient).generate(any());

        // Owner creates and populates a private conversation
        MvcResult createdRes = mockMvc.perform(post("/api/ai/chat/conversations")
                        .with(user("chat_owner_a").roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        Long privateConvId = objectMapper.readTree(createdRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", privateConvId)
                        .with(user("chat_owner_a").roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Private algorithm notes\"}"))
                .andExpect(status().isOk());

        // Intruder is blocked (404 Not Found without leaking ownership or content) on every operation
        mockMvc.perform(get("/api/ai/chat/conversations/{id}", privateConvId)
                        .with(user("chat_intruder_b").roles("STUDENT")))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/ai/chat/conversations/{id}/messages", privateConvId)
                        .with(user("chat_intruder_b").roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\": \"Injected message\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/ai/chat/conversations/{id}", privateConvId)
                        .with(user("chat_intruder_b").roles("STUDENT")))
                .andExpect(status().isNotFound());

        // Owner still has exact 2 messages
        assertThat(messageRepository.findByConversationIdOrderByCreatedAtAscIdAsc(privateConvId)).hasSize(2);

        // Deleting owner account cleanly purges their conversations without FK failure
        userService.deleteOwnStudentAccount(owner.getId(), "Password123!", "DELETE");
        assertThat(conversationRepository.findById(privateConvId)).isEmpty();
    }
}
