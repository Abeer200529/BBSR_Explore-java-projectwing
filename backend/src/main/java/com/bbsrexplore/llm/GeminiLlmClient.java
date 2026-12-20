package com.bbsrexplore.llm;

import com.bbsrexplore.config.LlmProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class GeminiLlmClient implements LlmClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiLlmClient.class);

    private static final String SYSTEM_PROMPT =
            "You are a helpful Bhubaneswar travel and exploration assistant for BBSR Explore. "
            + "Give concise, accurate suggestions for places, temples, cafes, food, and itineraries in Bhubaneswar.";

    private final LlmProperties properties;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GeminiLlmClient(LlmProperties properties, HttpClient llmHttpClient, ObjectMapper objectMapper) {
        this.properties = properties;
        this.httpClient = llmHttpClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public LlmResult generateReply(String userMessage) {
        if (!properties.isEnabled()) {
            return LlmResult.fallback(
                    "AI chat is currently disabled. Please browse places and categories directly.",
                    "DISABLED",
                    properties.getModel());
        }

        String apiKey = properties.getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("LLM call skipped: LLM_API_KEY is not configured.");
            return LlmResult.fallback(
                    "AI assistant is temporarily unavailable due to server configuration.",
                    "MISSING_API_KEY",
                    properties.getModel());
        }

        String url = String.format(
                "%s/v1beta/models/%s:generateContent?key=%s",
                properties.getBaseUrl().replaceAll("/+$", ""),
                properties.getModel(),
                apiKey);

        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of(
                        "parts", List.of(Map.of("text", SYSTEM_PROMPT))
                ),
                "contents", List.of(Map.of(
                        "role", "user",
                        "parts", List.of(Map.of("text", userMessage))
                )),
                "generationConfig", Map.of(
                        "maxOutputTokens", properties.getMaxOutputTokens(),
                        "temperature", 0.5
                )
        );

        String payload;
        try {
            payload = objectMapper.writeValueAsString(body);
        } catch (IOException ex) {
            return LlmResult.fallback(
                    "Unable to prepare your request for the AI assistant.",
                    "SERIALIZATION_ERROR",
                    properties.getModel());
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofMillis(properties.getReadTimeoutMs()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        int maxAttempts = Math.max(1, properties.getMaxRetries() + 1);
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                int status = response.statusCode();

                if (status >= 200 && status < 300) {
                    return parseSuccessResponse(response.body());
                }

                if (status == 429) {
                    log.warn("LLM provider returned HTTP 429 (attempt {}/{})", attempt, maxAttempts);
                    if (attempt == maxAttempts) {
                        return LlmResult.fallback(
                                "The AI assistant is busy right now. Please try again shortly.",
                                "QUOTA_EXCEEDED",
                                properties.getModel());
                    }
                    backoff(attempt);
                    continue;
                }

                if (status >= 500) {
                    log.warn("LLM provider returned HTTP {} (attempt {}/{})", status, attempt, maxAttempts);
                    if (attempt == maxAttempts) {
                        return LlmResult.fallback(
                                "The AI assistant is experiencing an outage. Please try again later.",
                                "PROVIDER_OUTAGE",
                                properties.getModel());
                    }
                    backoff(attempt);
                    continue;
                }

                log.warn("LLM provider rejected request with HTTP {}", status);
                return LlmResult.fallback(
                        "The AI assistant could not process your request right now.",
                        "PROVIDER_ERROR",
                        properties.getModel());

            } catch (HttpTimeoutException ex) {
                log.warn("LLM request timed out (attempt {}/{})", attempt, maxAttempts);
                if (attempt == maxAttempts) {
                    return LlmResult.fallback(
                            "The AI assistant took too long to respond. Please try again.",
                            "TIMEOUT",
                            properties.getModel());
                }
                backoff(attempt);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return LlmResult.fallback(
                        "The AI request was interrupted. Please try again.",
                        "INTERRUPTED",
                        properties.getModel());
            } catch (IOException ex) {
                log.warn("LLM network error (attempt {}/{}): {}", attempt, maxAttempts, ex.getMessage());
                if (attempt == maxAttempts) {
                    return LlmResult.fallback(
                            "Unable to reach the AI assistant right now. Please try again later.",
                            "PROVIDER_OUTAGE",
                            properties.getModel());
                }
                backoff(attempt);
            }
        }

        return LlmResult.fallback(
                "The AI assistant is currently unavailable.",
                "PROVIDER_OUTAGE",
                properties.getModel());
    }

    private LlmResult parseSuccessResponse(String responseBody) {
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            String text = root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText("");

            if (text.isBlank()) {
                return LlmResult.fallback(
                        "The AI assistant returned an empty response. Please rephrase your question.",
                        "EMPTY_RESPONSE",
                        properties.getModel());
            }

            JsonNode usage = root.path("usageMetadata");
            int promptTokens = usage.path("promptTokenCount").asInt(0);
            int completionTokens = usage.path("candidatesTokenCount").asInt(0);

            return LlmResult.ok(text, properties.getModel(), promptTokens, completionTokens);
        } catch (IOException ex) {
            return LlmResult.fallback(
                    "Unable to read the AI assistant response.",
                    "PARSE_ERROR",
                    properties.getModel());
        }
    }

    private void backoff(int attempt) {
        long delayMs = properties.getRetryBackoffMs() * attempt;
        if (delayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
