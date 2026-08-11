package com.vishal.aidebugassistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class owns ALL communication with Google's Gemini API.
 * Nothing else in the app should know about prompts or JSON parsing —
 * that separation is what makes it easy to swap Gemini for OpenAI later
 * without touching the controller or the database code.
 */
@Slf4j
@Service
public class GeminiService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Injected from application.properties -> gemini.api.key
    @Value("${gemini.api.key}")
    private String apiKey;

    // gemini-2.5-flash is fast and free-tier friendly; swap to gemini-2.5-pro for higher quality.
    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent";

    public GeminiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Simple holder for the three things we pull out of Gemini's answer.
     */
    public record DebugAnalysis(String exceptionType, String explanation, String fix) {}

    /**
     * Sends the stack trace to Gemini with a carefully structured prompt,
     * and parses the reply into (exceptionType, explanation, fix).
     */
    public DebugAnalysis analyzeStackTrace(String stackTrace) {
        String prompt = buildPrompt(stackTrace);

        // --- 1. Build the request body Gemini expects ---
        Map<String, Object> part = Map.of("text", prompt);
        Map<String, Object> content = Map.of("parts", List.of(part));
        Map<String, Object> requestBody = Map.of("contents", List.of(content));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        String url = GEMINI_URL + "?key=" + apiKey;

        // --- 2. Call Gemini ---
        String rawResponse;
        try {
            rawResponse = restTemplate.postForObject(url, requestEntity, String.class);
        } catch (Exception ex) {
            log.error("Gemini API call failed", ex);
            throw new RuntimeException("Failed to reach Gemini API: " + ex.getMessage(), ex);
        }

        // --- 3. Extract the model's text reply from Gemini's JSON envelope ---
        String modelText = extractText(rawResponse);

        // --- 4. Parse OUR structured format out of that text (see prompt below) ---
        return parseModelText(modelText);
    }

    /**
     * We ask Gemini to answer in a fixed, labeled format so we can reliably
     * split the reply into type / explanation / fix without a second AI call.
     */
    private String buildPrompt(String stackTrace) {
        return """
                You are a senior Java engineer helping debug a production exception.
                Given the stack trace below, respond ONLY in this exact format, with no markdown, no extra commentary:

                TYPE: <the exception class name, e.g. java.lang.NullPointerException>
                EXPLANATION: <2-4 sentences explaining the root cause in plain language>
                FIX: <concrete, actionable steps or code changes to fix it>

                Stack trace:
                %s
                """.formatted(stackTrace);
    }

    /**
     * Gemini wraps the actual answer inside:
     * candidates[0].content.parts[0].text
     * This method digs that text out safely.
     */
    private String extractText(String rawJson) {
        try {
            JsonNode root = objectMapper.readTree(rawJson);
            return root.path("candidates").get(0)
                    .path("content").path("parts").get(0)
                    .path("text").asText();
        } catch (Exception ex) {
            log.error("Could not parse Gemini response: {}", rawJson, ex);
            throw new RuntimeException("Unexpected Gemini response format", ex);
        }
    }

    /**
     * Splits the "TYPE: ... EXPLANATION: ... FIX: ..." text into the three fields.
     * Falls back gracefully if Gemini doesn't follow the format perfectly.
     */
    private DebugAnalysis parseModelText(String text) {
        String type = extractSection(text, "TYPE:", "EXPLANATION:");
        String explanation = extractSection(text, "EXPLANATION:", "FIX:");
        String fix = extractSection(text, "FIX:", null);

        if (type.isBlank()) type = "Unknown";
        if (explanation.isBlank()) explanation = text.trim(); // fallback: dump whole reply

        return new DebugAnalysis(type.trim(), explanation.trim(), fix.trim());
    }

    private String extractSection(String text, String startLabel, String endLabel) {
        int startIdx = text.indexOf(startLabel);
        if (startIdx == -1) return "";
        startIdx += startLabel.length();

        int endIdx = (endLabel != null) ? text.indexOf(endLabel, startIdx) : -1;
        if (endIdx == -1) endIdx = text.length();

        return text.substring(startIdx, endIdx).trim();
    }
}
