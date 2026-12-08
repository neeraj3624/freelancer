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

@Service
public class AiService {

	@Value("${groq.api.key:}")
    private String GROQ_API_KEY;
	
	@Value("${gemini.api.key}")
    private String GEMINI_API_KEY;

    private final RestTemplate restTemplate = new RestTemplate();

    // =========================
    // ✅ GEMINI METHOD
    // =========================
    
 // =========================
 // ✅ GEMINI METHOD (WITH 3 MODELS + RETRY)
 // =========================
 public String generateWithGemini(String prompt) {

     String[] models = {
             "models/gemini-2.5-flash",
             "models/gemini-2.0-flash",
             "models/gemini-2.0-flash-lite"
     };

     for (String model : models) {

         int retries = 3;

         while (retries-- > 0) {
             try {

                 String url = "https://generativelanguage.googleapis.com/v1beta/"
                         + model + ":generateContent?key=" + GEMINI_API_KEY;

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

                 ResponseEntity<Map> response =
                         restTemplate.postForEntity(url, request, Map.class);

                 return extractGeminiText(response.getBody());

             } catch (Exception e) {
                 System.out.println("❌ Gemini failed: " + model + " retries left: " + retries);
                 sleep();
             }
         }
     }

     throw new RuntimeException("All Gemini models failed");
 }
 

//=========================
//✅ GROQ METHOD (WITH 3 MODELS + RETRY)
//=========================
public String generateWithGroq(String prompt) {

  String[] models = {
          "llama-3.1-70b-versatile",
          "llama-3.1-8b-instant",
          "mixtral-8x7b-32768"
  };

  for (String model : models) {

      int retries = 3;

      while (retries-- > 0) {
          try {

              String url = "https://api.groq.com/openai/v1/chat/completions";

              HttpHeaders headers = new HttpHeaders();
              headers.setContentType(MediaType.APPLICATION_JSON);
              headers.setBearerAuth(GROQ_API_KEY);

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
                      restTemplate.postForEntity(url, request, Map.class);

              return extractGroqText(response.getBody());

          } catch (Exception e) {
              System.out.println("❌ Groq failed: " + model + " retries left: " + retries);
              sleep();
          }
      }
  }

  throw new RuntimeException("All Groq models failed");
}

    // =========================
    // 🔍 GEMINI RESPONSE PARSER
    // =========================
    private String extractGeminiText(Map body) {
        try {
            List candidates = (List) body.get("candidates");
            Map first = (Map) candidates.get(0);

            Map content = (Map) first.get("content");
            List parts = (List) content.get("parts");

            Map textPart = (Map) parts.get(0);

            return (String) textPart.get("text");

        } catch (Exception e) {
            return "Gemini parsing failed";
        }
    }

    // =========================
    // 🔍 GROQ RESPONSE PARSER
    // =========================
    private String extractGroqText(Map body) {
        try {
            List choices = (List) body.get("choices");
            Map first = (Map) choices.get(0);

            Map message = (Map) first.get("message");

            return (String) message.get("content");

        } catch (Exception e) {
            return "Groq parsing failed";
        }
    }
    
    private void sleep() {
        try {
            Thread.sleep(1500);
        } catch (InterruptedException ignored) {}
    }
    
}