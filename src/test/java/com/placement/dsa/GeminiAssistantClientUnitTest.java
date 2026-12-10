package com.placement.dsa;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.dsa.ai.chat.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GeminiAssistantClientUnitTest {

    @AfterEach
    void clearProps() {
        System.clearProperty("GEMINI_API_KEY");
        System.clearProperty("GOOGLE_API_KEY");
        System.clearProperty("AI_API_KEY");
        System.clearProperty("GEMINI_MODEL");
    }

    @Test
    @DisplayName("Gemini REST client formats multi-turn payload, x-goog-api-key header, and parses Google Search grounding sources")
    void testGeminiPayloadAndGroundingSources() throws Exception {
        AtomicReference<String> capturedUrl = new AtomicReference<>();
        AtomicReference<Map<String, String>> capturedHeaders = new AtomicReference<>();
        AtomicReference<String> capturedBody = new AtomicReference<>();

        GeminiAssistantClient client = new GeminiAssistantClient() {
            @Override
            protected HttpResponseData executeHttpPost(String url, Map<String, String> headers, String jsonBody) {
                capturedUrl.set(url);
                capturedHeaders.set(headers);
                capturedBody.set(jsonBody);
                String responseJson = """
                        {
                          "modelVersion": "gemini-3.5-flash-lite",
                          "candidates": [
                            {
                              "content": {
                                "role": "model",
                                "parts": [
                                  {"text": "## Verified Summary\\nJava 21 is a Long-Term Support release."}
                                ]
                              },
                              "groundingMetadata": {
                                "webSearchQueries": ["Java LTS official release"],
                                "groundingChunks": [
                                  {
                                    "web": {
                                      "uri": "https://docs.oracle.com/en/java/",
                                      "title": "Oracle Java Documentation"
                                    }
                                  },
                                  {
                                    "web": {
                                      "uri": "https://docs.oracle.com/en/java/",
                                      "title": "Duplicate URL Should Deduplicate"
                                    }
                                  }
                                ]
                              }
                            }
                          ]
                        }
                        """;
                return new HttpResponseData(200, responseJson);
            }
        };

        ReflectionTestUtils.setField(client, "allowEnv", false);
        ReflectionTestUtils.setField(client, "allowDotEnv", false);
        ReflectionTestUtils.setField(client, "assistantApiKey", "AIzaTestGeminiSecretKey123");

        assertThat(client.isConfigured()).isTrue();
        assertThat(client.getActiveModelName()).isEqualTo("gemini-3.5-flash-lite");

        AssistantCompletionResult result = client.generate(new AssistantCompletionRequest(
                List.of(
                        new AssistantTurn("USER", "What is Java?"),
                        new AssistantTurn("ASSISTANT", "Java is an object-oriented programming language.")
                ),
                "Be strictly factual.",
                "What are the latest Java LTS details?",
                true,
                0.2,
                2048
        ));

        assertThat(capturedUrl.get()).isEqualTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent");
        assertThat(capturedHeaders.get()).containsEntry("x-goog-api-key", "AIzaTestGeminiSecretKey123");

        JsonNode reqJson = new ObjectMapper().readTree(capturedBody.get());
        assertThat(reqJson.path("system_instruction").path("parts").get(0).path("text").asText()).isEqualTo("Be strictly factual.");
        assertThat(reqJson.path("contents")).hasSize(3);
        assertThat(reqJson.path("contents").get(0).path("role").asText()).isEqualTo("user");
        assertThat(reqJson.path("contents").get(1).path("role").asText()).isEqualTo("model");
        assertThat(reqJson.path("contents").get(2).path("role").asText()).isEqualTo("user");
        assertThat(reqJson.path("tools").get(0).has("googleSearch")).isTrue();

        assertThat(result.text()).contains("Java 21 is a Long-Term Support release.");
        assertThat(result.modelName()).isEqualTo("gemini-3.5-flash-lite");
        assertThat(result.sources()).containsExactly(new AssistantSourceDto("Oracle Java Documentation", "https://docs.oracle.com/en/java/"));
    }

    @Test
    @DisplayName("Test 8: Missing or invalid Gemini API keys fail honestly without leaking secret or faking output")
    void testInvalidAndMissingApiKeyErrors() {
        GeminiAssistantClient unconfigured = new GeminiAssistantClient();
        ReflectionTestUtils.setField(unconfigured, "allowEnv", false);
        ReflectionTestUtils.setField(unconfigured, "allowDotEnv", false);
        assertThat(unconfigured.isConfigured()).isFalse();

        assertThatThrownBy(() -> unconfigured.generate(
                new AssistantCompletionRequest(List.of(), "sys", "Summarize this", false, 0.2, 512)))
                .isInstanceOf(AssistantException.class)
                .satisfies(ex -> assertThat(((AssistantException) ex).getErrorKind())
                        .isEqualTo(AssistantException.ErrorKind.API_KEY_MISSING));

        GeminiAssistantClient invalidKeyClient = new GeminiAssistantClient() {
            @Override
            protected HttpResponseData executeHttpPost(String url, Map<String, String> headers, String jsonBody) {
                return new HttpResponseData(400,
                        "{\"error\":{\"code\":400,\"message\":\"API key not valid: AIzaBrokenKey999\",\"status\":\"INVALID_ARGUMENT\"}}");
            }
        };
        ReflectionTestUtils.setField(invalidKeyClient, "allowEnv", false);
        ReflectionTestUtils.setField(invalidKeyClient, "allowDotEnv", false);
        ReflectionTestUtils.setField(invalidKeyClient, "assistantApiKey", "AIzaBrokenKey999");

        assertThatThrownBy(() -> invalidKeyClient.generate(
                new AssistantCompletionRequest(List.of(), "sys", "Hello", false, 0.2, 512)))
                .isInstanceOf(AssistantException.class)
                .satisfies(ex -> {
                    AssistantException ae = (AssistantException) ex;
                    assertThat(ae.getErrorKind()).isEqualTo(AssistantException.ErrorKind.INVALID_API_KEY);
                    assertThat(ae.getMessage()).doesNotContain("AIzaBrokenKey999");
                });
    }

    @Test
    @DisplayName("Test 9: Network IO failures and HTTP 429 rate limits throw typed AssistantException cleanly")
    void testNetworkFailureAndRateLimit() {
        GeminiAssistantClient offlineClient = new GeminiAssistantClient() {
            @Override
            protected HttpResponseData executeHttpPost(String url, Map<String, String> headers, String jsonBody)
                    throws IOException {
                throw new IOException("No internet route for key AIzaSecretOffline");
            }
        };
        ReflectionTestUtils.setField(offlineClient, "allowEnv", false);
        ReflectionTestUtils.setField(offlineClient, "allowDotEnv", false);
        ReflectionTestUtils.setField(offlineClient, "assistantApiKey", "AIzaSecretOffline");

        assertThatThrownBy(() -> offlineClient.generate(
                new AssistantCompletionRequest(List.of(), "sys", "Explain graphs", false, 0.2, 512)))
                .isInstanceOf(AssistantException.class)
                .satisfies(ex -> {
                    AssistantException ae = (AssistantException) ex;
                    assertThat(ae.getErrorKind()).isEqualTo(AssistantException.ErrorKind.NETWORK_ERROR);
                    assertThat(ae.getMessage()).contains("internet connection").doesNotContain("AIzaSecretOffline");
                });

        GeminiAssistantClient rateLimitedClient = new GeminiAssistantClient() {
            @Override
            protected HttpResponseData executeHttpPost(String url, Map<String, String> headers, String jsonBody) {
                return new HttpResponseData(429, "{\"error\":{\"message\":\"Quota exceeded\"}}");
            }
        };
        ReflectionTestUtils.setField(rateLimitedClient, "allowEnv", false);
        ReflectionTestUtils.setField(rateLimitedClient, "allowDotEnv", false);
        ReflectionTestUtils.setField(rateLimitedClient, "assistantApiKey", "AIzaQuotaKey");

        assertThatThrownBy(() -> rateLimitedClient.generate(
                new AssistantCompletionRequest(List.of(), "sys", "Explain graphs", false, 0.2, 512)))
                .isInstanceOf(AssistantException.class)
                .satisfies(ex -> assertThat(((AssistantException) ex).getErrorKind())
                        .isEqualTo(AssistantException.ErrorKind.RATE_LIMITED));
    }

    @Test
    @DisplayName("Intent detection and boundary-preserving TextChunker behave deterministically")
    void testIntentDetectionAndTextChunker() {
        assertThat(PromptIntentDetector.detect("Summarize this chapter about CPU scheduling", false, null))
                .isEqualTo(DetectedIntent.SUMMARIZATION);
        assertThat(PromptIntentDetector.detect("Explain this in simple English for beginners", false, null))
                .isEqualTo(DetectedIntent.SIMPLE_EXPLANATION);
        assertThat(PromptIntentDetector.detect("Explain Machine Learning", false, null))
                .isEqualTo(DetectedIntent.CONCEPT_EXPLANATION);
        assertThat(PromptIntentDetector.detect("What are the advantages?", true, null))
                .isEqualTo(DetectedIntent.FOLLOW_UP);
        assertThat(PromptIntentDetector.detect("Summarize your previous answer", true, null))
                .isEqualTo(DetectedIntent.FOLLOW_UP);
        assertThat(PromptIntentDetector.detect("Give me real-world examples of hash maps", false, null))
                .isEqualTo(DetectedIntent.EXAMPLES_REQUEST);
        assertThat(PromptIntentDetector.detect("What are the latest 2026 release notes?", false, null))
                .isEqualTo(DetectedIntent.WEB_GROUNDED_QA);

        String longDoc = ("Distributed consensus ensures replicated logs agree even under partial network partitions. "
                + "Algorithms like Raft separate leader election from log replication and safety verification.\n\n")
                .repeat(180);
        List<String> chunks = TextChunker.chunkText(longDoc, 10_000, 400);
        assertThat(chunks.size()).isGreaterThan(1);
        assertThat(chunks).allSatisfy(chunk -> assertThat(chunk.length()).isLessThanOrEqualTo(10_000));
        assertThat(chunks.get(0)).contains("Distributed consensus");
        assertThat(chunks.get(chunks.size() - 1)).contains("safety verification");
    }

    @Test
    @DisplayName("Primary model 503 high-demand automatically falls back to alternate supported Gemini model")
    void testFallbackOn503HighDemand() {
        GeminiAssistantClient fallbackClient = new GeminiAssistantClient() {
            @Override
            protected HttpResponseData executeHttpPost(String url, Map<String, String> headers, String jsonBody) {
                if (url.contains("gemini-3.5-flash-lite")) {
                    return new HttpResponseData(503, "{\"error\":{\"message\":\"High demand\"}}");
                }
                return new HttpResponseData(200,
                        "{\"modelVersion\":\"gemini-3.8-flash\",\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"Fallback succeeded.\"}]}}]}");
            }
        };
        ReflectionTestUtils.setField(fallbackClient, "allowEnv", false);
        ReflectionTestUtils.setField(fallbackClient, "allowDotEnv", false);
        ReflectionTestUtils.setField(fallbackClient, "assistantApiKey", "AIzaFallbackTestKey");

        AssistantCompletionResult result = fallbackClient.generate(
                new AssistantCompletionRequest(List.of(), "sys", "Explain DFS", false, 0.2, 512));
        assertThat(result.text()).isEqualTo("Fallback succeeded.");
        assertThat(result.modelName()).isEqualTo("gemini-3.8-flash");
    }
}
