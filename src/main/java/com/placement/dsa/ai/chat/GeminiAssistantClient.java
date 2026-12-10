package com.placement.dsa.ai.chat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.dsa.ai.chat.AssistantException.ErrorKind;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Modular Google Gemini API client using Gemini's official v1beta generateContent REST API
 * over Java 17 HttpClient. Supports multi-turn context, system_instruction, Google Search
 * grounding (with source links), timeouts, rate-limit handling, and zero secret exposure.
 */
@Component
public class GeminiAssistantClient implements AssistantModelClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiAssistantClient.class);
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();
    private static final String DEFAULT_API_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models";
    private static final String DEFAULT_MODEL = "gemini-3.5-flash-lite";
    private static final List<String> DEFAULT_MODEL_FALLBACK_ORDER = List.of(
            "gemini-3.5-flash-lite",
            "gemini-3.8-flash",
            "gemini-4-hydrogen"
    );

    public record HttpResponseData(int statusCode, String body) {}

    private volatile HttpClient httpClient;

    @Value("${app.assistant.gemini.api-key:}")
    private String assistantApiKey = "";

    @Value("${gemini.api.key:}")
    private String geminiApiKeyProp = "";

    @Value("${ai.api.key:}")
    private String aiApiKeyProp = "";

    @Value("${app.assistant.gemini.model:" + DEFAULT_MODEL + "}")
    private String configuredModel = DEFAULT_MODEL;

    @Value("${app.assistant.gemini.api-url:" + DEFAULT_API_BASE_URL + "}")
    private String apiBaseUrl = DEFAULT_API_BASE_URL;

    @Value("${app.assistant.allow-env:${app.mail.allow-env:true}}")
    private boolean allowEnv = true;

    @Value("${app.assistant.allow-dotenv:${app.mail.allow-dotenv:true}}")
    private boolean allowDotEnv = true;

    @Override
    public String getProviderId() {
        return "gemini";
    }

    @Override
    public String getDisplayName() {
        return "Google Gemini (" + getActiveModelName() + ")";
    }

    @Override
    public String getActiveModelName() {
        String envModel = resolveConfigValue("", "GEMINI_MODEL");
        if (!envModel.isEmpty()) {
            return sanitizeModelId(envModel);
        }
        if (configuredModel != null && !configuredModel.isBlank()) {
            return sanitizeModelId(configuredModel);
        }
        return DEFAULT_MODEL;
    }

    @Override
    public boolean isConfigured() {
        return !getEffectiveApiKey().isEmpty();
    }

    @Override
    public AssistantCompletionResult generate(AssistantCompletionRequest request) {
        if (request == null || request.userMessage() == null || request.userMessage().isBlank()) {
            throw new AssistantException(ErrorKind.BAD_REQUEST, "Input message cannot be empty.");
        }

        String apiKey = getEffectiveApiKey();
        if (apiKey.isEmpty()) {
            throw new AssistantException(
                    ErrorKind.API_KEY_MISSING,
                    "Gemini API key is not configured on the server. Set GEMINI_API_KEY (or AI_API_KEY) in environment variables to enable live AI responses."
            );
        }

        String primaryModel = getActiveModelName();
        String baseUrl = (apiBaseUrl != null && !apiBaseUrl.isBlank()) ? apiBaseUrl.trim() : DEFAULT_API_BASE_URL;
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        List<String> candidatesToTry = resolveCandidateModels(primaryModel);
        String payloadJson;
        try {
            payloadJson = buildRequestJson(request);
        } catch (IOException e) {
            throw new AssistantException(ErrorKind.BAD_REQUEST, "Unable to serialize AI request payload.", e);
        }

        AssistantException lastRetryableError = null;
        for (int i = 0; i < candidatesToTry.size(); i++) {
            String model = candidatesToTry.get(i);
            String endpoint = baseUrl + "/" + model + ":generateContent";
            try {
                HttpResponseData response = executeHttpPost(
                        endpoint,
                        Map.of("x-goog-api-key", apiKey),
                        payloadJson
                );
                return parseGeminiResponse(response, model, apiKey);
            } catch (AssistantException e) {
                boolean hasNextCandidate = (i + 1) < candidatesToTry.size();
                if (hasNextCandidate && isRetryableModelError(e)) {
                    log.warn("Gemini model '{}' temporarily unavailable ({}); trying fallback model '{}'.",
                            model, e.getErrorKind(), candidatesToTry.get(i + 1));
                    lastRetryableError = e;
                    continue;
                }
                throw e;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Gemini API call interrupted for model {}", model);
                throw new AssistantException(ErrorKind.NETWORK_ERROR, "AI request was interrupted. Please try again.", e);
            } catch (IOException e) {
                log.error("Gemini network/IO failure for model {}: {}", model, sanitizeSecrets(e.getMessage(), apiKey));
                throw new AssistantException(
                        ErrorKind.NETWORK_ERROR,
                        "Unable to reach Google Gemini AI service. Please check your internet connection and try again.",
                        e
                );
            } catch (Exception e) {
                log.error("Unexpected Gemini client failure for model {}: {}", model, sanitizeSecrets(e.getMessage(), apiKey));
                throw new AssistantException(
                        ErrorKind.SERVICE_UNAVAILABLE,
                        "Unexpected error communicating with Google Gemini AI. Please try again shortly.",
                        e
                );
            }
        }
        throw lastRetryableError != null ? lastRetryableError
                : new AssistantException(ErrorKind.SERVICE_UNAVAILABLE, "All Gemini models are currently unavailable.");
    }

    private List<String> resolveCandidateModels(String primaryModel) {
        if (!DEFAULT_MODEL.equals(primaryModel)) {
            return List.of(primaryModel);
        }
        return DEFAULT_MODEL_FALLBACK_ORDER;
    }

    private boolean isRetryableModelError(AssistantException e) {
        return e.getErrorKind() == ErrorKind.SERVICE_UNAVAILABLE
                || (e.getErrorKind() == ErrorKind.BAD_REQUEST && e.getMessage() != null && e.getMessage().contains("HTTP 404"));
    }

    private String buildRequestJson(AssistantCompletionRequest request) throws IOException {
        Map<String, Object> root = new LinkedHashMap<>();

        if (request.systemInstruction() != null && !request.systemInstruction().isBlank()) {
            root.put("system_instruction", Map.of(
                    "parts", List.of(Map.of("text", request.systemInstruction()))
            ));
        }

        List<Map<String, Object>> contents = new ArrayList<>();
        if (request.history() != null) {
            for (AssistantTurn turn : request.history()) {
                if (turn == null || turn.content() == null || turn.content().isBlank()) {
                    continue;
                }
                String geminiRole = "ASSISTANT".equalsIgnoreCase(turn.role()) || "model".equalsIgnoreCase(turn.role())
                        ? "model"
                        : "user";
                appendTurnMerged(contents, geminiRole, turn.content());
            }
        }
        appendTurnMerged(contents, "user", request.userMessage());
        root.put("contents", contents);

        Map<String, Object> generationConfig = new LinkedHashMap<>();
        generationConfig.put("temperature", request.temperature());
        if (request.maxOutputTokens() > 0) {
            generationConfig.put("maxOutputTokens", request.maxOutputTokens());
        }
        root.put("generationConfig", generationConfig);

        if (request.enableGoogleSearch()) {
            root.put("tools", List.of(Map.of("googleSearch", Map.of())));
        }

        return JSON_MAPPER.writeValueAsString(root);
    }

    @SuppressWarnings("unchecked")
    private void appendTurnMerged(List<Map<String, Object>> contents, String role, String text) {
        if (!contents.isEmpty()) {
            Map<String, Object> last = contents.get(contents.size() - 1);
            if (role.equals(last.get("role"))) {
                Object partsObj = last.get("parts");
                if (partsObj instanceof List<?> existingParts) {
                    List<Map<String, Object>> updated = new ArrayList<>();
                    for (Object p : existingParts) {
                        if (p instanceof Map<?, ?> m) {
                            updated.add((Map<String, Object>) m);
                        }
                    }
                    updated.add(Map.of("text", text));
                    last.put("parts", updated);
                    return;
                }
            }
        }
        Map<String, Object> turnMap = new LinkedHashMap<>();
        turnMap.put("role", role);
        turnMap.put("parts", List.of(Map.of("text", text)));
        contents.add(turnMap);
    }

    private AssistantCompletionResult parseGeminiResponse(HttpResponseData response, String model, String apiKey) {
        int status = response != null ? response.statusCode() : 0;
        String body = response != null ? response.body() : "";

        if (status == 401 || status == 403) {
            String apiMsg = extractErrorMessage(body, apiKey);
            log.error("Gemini API auth error HTTP {} for model {}: {}", status, model, apiMsg);
            throw new AssistantException(
                    ErrorKind.INVALID_API_KEY,
                    "Gemini API key is invalid or unauthorized. Please verify GEMINI_API_KEY."
                            + (apiMsg.isEmpty() ? "" : " (" + apiMsg + ")")
            );
        }
        if (status == 429) {
            log.warn("Gemini API rate limit HTTP 429 for model {}", model);
            throw new AssistantException(
                    ErrorKind.RATE_LIMITED,
                    "Gemini API rate limit reached. Please wait a moment and try again."
            );
        }
        if (status >= 400) {
            String apiMsg = extractErrorMessage(body, apiKey);
            String lower = apiMsg.toLowerCase(Locale.ROOT);
            if (status == 400 && (lower.contains("api key") || lower.contains("api_key_invalid") || lower.contains("key not valid"))) {
                throw new AssistantException(
                        ErrorKind.INVALID_API_KEY,
                        "Gemini API key appears invalid. Verify GEMINI_API_KEY on the server."
                );
            }
            if (status >= 500) {
                throw new AssistantException(
                        ErrorKind.SERVICE_UNAVAILABLE,
                        "Google Gemini service returned a temporary server error (HTTP " + status + "). Please try again shortly."
                );
            }
            throw new AssistantException(
                    ErrorKind.BAD_REQUEST,
                    "Gemini API rejected the request (HTTP " + status + ")" + (apiMsg.isEmpty() ? "." : ": " + apiMsg)
            );
        }

        if (body == null || body.isBlank()) {
            throw new AssistantException(ErrorKind.SERVICE_UNAVAILABLE, "Gemini API returned an empty response.");
        }

        try {
            JsonNode root = JSON_MAPPER.readTree(body);
            JsonNode promptFeedback = root.path("promptFeedback");
            if (promptFeedback.hasNonNull("blockReason")) {
                throw new AssistantException(
                        ErrorKind.BAD_REQUEST,
                        "The request could not be answered due to safety policies (" + promptFeedback.get("blockReason").asText() + ")."
                );
            }

            JsonNode candidates = root.path("candidates");
            if (!candidates.isArray() || candidates.isEmpty()) {
                throw new AssistantException(
                        ErrorKind.SERVICE_UNAVAILABLE,
                        "Gemini did not return any response candidate. Please rephrase and try again."
                );
            }

            JsonNode firstCandidate = candidates.get(0);
            StringBuilder textOut = new StringBuilder();
            JsonNode parts = firstCandidate.path("content").path("parts");
            if (parts.isArray()) {
                for (JsonNode part : parts) {
                    if (part.hasNonNull("text")) {
                        if (textOut.length() > 0) {
                            textOut.append("\n");
                        }
                        textOut.append(part.get("text").asText());
                    }
                }
            }

            String finalText = textOut.toString().trim();
            if (finalText.isEmpty()) {
                String finishReason = firstCandidate.path("finishReason").asText("");
                throw new AssistantException(
                        ErrorKind.SERVICE_UNAVAILABLE,
                        finishReason.isEmpty()
                                ? "Gemini returned an empty reply. Please try again."
                                : "Gemini finished without text output (" + finishReason + "). Please rephrase your request."
                );
            }

            List<AssistantSourceDto> sources = extractGroundingSources(firstCandidate.path("groundingMetadata"));
            String modelVersion = root.hasNonNull("modelVersion") ? root.get("modelVersion").asText() : model;
            return new AssistantCompletionResult(finalText, modelVersion, sources);
        } catch (AssistantException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to parse Gemini JSON response: {}", sanitizeSecrets(e.getMessage(), apiKey));
            throw new AssistantException(
                    ErrorKind.SERVICE_UNAVAILABLE,
                    "Unable to parse response from Google Gemini AI service.",
                    e
            );
        }
    }

    private List<AssistantSourceDto> extractGroundingSources(JsonNode groundingMetadata) {
        List<AssistantSourceDto> sources = new ArrayList<>();
        if (groundingMetadata == null || groundingMetadata.isMissingNode()) {
            return sources;
        }
        JsonNode chunks = groundingMetadata.path("groundingChunks");
        if (!chunks.isArray()) {
            return sources;
        }
        Set<String> seenUrls = new LinkedHashSet<>();
        for (JsonNode chunk : chunks) {
            JsonNode web = chunk.path("web");
            if (web.isMissingNode()) {
                continue;
            }
            String uri = web.path("uri").asText("").trim();
            if (!(uri.startsWith("https://") || uri.startsWith("http://"))) {
                continue;
            }
            if (!seenUrls.add(uri)) {
                continue;
            }
            String title = web.path("title").asText("").trim();
            if (title.isEmpty()) {
                title = uri;
            }
            sources.add(new AssistantSourceDto(title, uri));
        }
        return sources;
    }

    private String extractErrorMessage(String body, String apiKey) {
        if (body == null || body.isBlank()) {
            return "";
        }
        try {
            JsonNode root = JSON_MAPPER.readTree(body);
            JsonNode errMsg = root.path("error").path("message");
            if (!errMsg.isMissingNode() && errMsg.isTextual()) {
                return truncateSafe(sanitizeSecrets(errMsg.asText(), apiKey), 180);
            }
        } catch (Exception ignored) {
            // Non-JSON response
        }
        return truncateSafe(sanitizeSecrets(body.trim(), apiKey), 180);
    }

    protected HttpResponseData executeHttpPost(String url, Map<String, String> headers, String jsonBody)
            throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(45))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8));
        if (headers != null) {
            headers.forEach(builder::header);
        }
        HttpResponse<String> response = getHttpClient()
                .send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return new HttpResponseData(response.statusCode(), response.body());
    }

    private HttpClient getHttpClient() {
        HttpClient client = this.httpClient;
        if (client == null) {
            synchronized (this) {
                client = this.httpClient;
                if (client == null) {
                    client = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(15))
                            .build();
                    this.httpClient = client;
                }
            }
        }
        return client;
    }

    private String getEffectiveApiKey() {
        String key = resolveConfigValue(assistantApiKey, "GEMINI_API_KEY");
        if (!key.isEmpty()) return key;
        key = resolveConfigValue(geminiApiKeyProp, "GOOGLE_API_KEY");
        if (!key.isEmpty()) return key;
        return resolveConfigValue(aiApiKeyProp, "AI_API_KEY");
    }

    private String resolveConfigValue(String springPropValue, String envKey) {
        if (springPropValue != null && !springPropValue.trim().isEmpty()) {
            return springPropValue.trim();
        }
        String envVal = readEnv(envKey);
        if (envVal != null && !envVal.trim().isEmpty()) {
            return envVal.trim();
        }
        String sysVal = System.getProperty(envKey);
        if (sysVal != null && !sysVal.trim().isEmpty()) {
            return sysVal.trim();
        }
        String dotEnvVal = readFromDotEnv(envKey);
        if (dotEnvVal != null && !dotEnvVal.trim().isEmpty()) {
            return dotEnvVal.trim();
        }
        return "";
    }

    protected String readEnv(String key) {
        if (!allowEnv) {
            return null;
        }
        return System.getenv(key);
    }

    protected String readFromDotEnv(String key) {
        if (!allowDotEnv) {
            return null;
        }
        File envFile = new File(System.getProperty("user.dir"), ".env");
        if (!envFile.exists()) {
            envFile = new File(".env");
        }
        if (!envFile.exists() || !envFile.isFile()) {
            return null;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(envFile, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("export ")) {
                    trimmed = trimmed.substring(7).trim();
                }
                int eqIdx = trimmed.indexOf('=');
                if (eqIdx <= 0) {
                    continue;
                }
                if (!trimmed.substring(0, eqIdx).trim().equals(key)) {
                    continue;
                }
                String val = trimmed.substring(eqIdx + 1).trim();
                if (val.length() >= 2 && ((val.startsWith("\"") && val.endsWith("\""))
                        || (val.startsWith("'") && val.endsWith("'")))) {
                    val = val.substring(1, val.length() - 1);
                }
                return val.isEmpty() ? null : val;
            }
        } catch (Exception e) {
            log.warn("Unable to read .env safely: {}", e.getMessage());
        }
        return null;
    }

    private String sanitizeModelId(String raw) {
        String clean = raw.trim();
        if (clean.startsWith("models/")) {
            clean = clean.substring(7);
        }
        return clean.replaceAll("[^a-zA-Z0-9._-]", "");
    }

    private String sanitizeSecrets(String raw, String apiKey) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String result = raw;
        if (apiKey != null && !apiKey.isEmpty() && result.contains(apiKey)) {
            result = result.replace(apiKey, "[REDACTED]");
        }
        return result;
    }

    private String truncateSafe(String s, int maxLen) {
        if (s == null) return "";
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }
}
