package com.freelancer.ai_freelancing_detector.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GeminiService {

    @Value("${groq.api.key:}")
    private String groqApiKey;

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    public String generateText(String prompt) {

        RestTemplate restTemplate = new RestTemplate();

        String[] models = {
            "llama-3.3-70b-versatile",
            "llama-3.1-8b-instant"
        };

        for (String model : models) {

            int retries = 3;

            while (retries-- > 0) {
                try {
                    String url =
                        "https://api.groq.com/openai/v1/chat/completions";

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.setBearerAuth(groqApiKey);

                    Map<String, Object> body = Map.of(
                        "model", model,
                        "messages", List.of(
                            Map.of(
                                "role", "user",
                                "content", prompt
                            )
                        )
                    );

                    HttpEntity<Map<String, Object>> request =
                        new HttpEntity<>(body, headers);

                    ResponseEntity<Map> response =
                        restTemplate.postForEntity(
                            url,
                            request,
                            Map.class
                        );

                    return extractGroqText(response.getBody());

                } catch (Exception e) {
                    System.out.println(
                        "Model failed: " + model
                        + ", retries left: " + retries
                        + ", error: " + e.getMessage()
                    );

                    try {
                        Thread.sleep(1500);
                    } catch (InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();

                        throw new RuntimeException(
                            "AI request interrupted",
                            interruptedException
                        );
                    }
                }
            }
        }

        throw new RuntimeException("All Groq models failed");
    }

    private String extractGroqText(Map<?, ?> body) {

        if (body == null) {
            throw new RuntimeException("Empty response from Groq");
        }

        try {
            List<?> choices = (List<?>) body.get("choices");
            Map<?, ?> firstChoice = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) firstChoice.get("message");

            return String.valueOf(message.get("content"));

        } catch (Exception e) {
            throw new RuntimeException(
                "Unable to parse Groq response",
                e
            );
        }
    }

    public String generateText1(String prompt) {

        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            throw new RuntimeException(
                "GEMINI_API_KEY environment variable is not configured"
            );
        }

        RestTemplate restTemplate = new RestTemplate();

        String url =
            "https://generativelanguage.googleapis.com/v1beta/"
            + "models/gemini-2.5-flash:generateContent?key="
            + geminiApiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
            "contents", List.of(
                Map.of(
                    "parts", List.of(
                        Map.of("text", prompt)
                    )
                )
            )
        );

        HttpEntity<Map<String, Object>> request =
            new HttpEntity<>(body, headers);

        ResponseEntity<String> response =
            restTemplate.postForEntity(
                url,
                request,
                String.class
            );

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.getBody());

            return root
                .path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text")
                .asText();

        } catch (Exception e) {
            throw new RuntimeException(
                "Unable to parse Gemini response",
                e
            );
        }
    }
}