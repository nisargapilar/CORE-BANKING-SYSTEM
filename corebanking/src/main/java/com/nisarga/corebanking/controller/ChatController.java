package com.nisarga.corebanking.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
  private static final String PROMPT = """
      Classify the banking question. Reply only with JSON:
      {"action": "BALANCE" or "HISTORY" or "UNKNOWN", "account": "account digits mentioned, or empty"}
      Requests to move money are UNKNOWN.
      """;

  private final RestClient client = RestClient.create();
  private final ObjectMapper mapper;
  private final String key;
  private final String model;

  public ChatController(ObjectMapper mapper,
      @Value("${gemini.api.key}") String key,
      @Value("${gemini.model}") String model) {
    this.mapper = mapper;
    this.key = key;
    this.model = model;
  }

  public record ChatRequest(@NotBlank @Size(max = 300) String message) {
  }

  @PostMapping
  public JsonNode chat(@Valid @RequestBody ChatRequest request) {
    var body = Map.of(
        "systemInstruction", Map.of("parts", List.of(Map.of("text", PROMPT))),
        "contents", List.of(Map.of("parts", List.of(Map.of("text", request.message())))),
        "generationConfig", Map.of("responseMimeType", "application/json"));

    JsonNode response;
    try {
      response = client.post()
          .uri("https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent", model)
          .header("x-goog-api-key", key)
          .body(body)
          .retrieve()
          .body(JsonNode.class);
    } catch (org.springframework.web.client.RestClientException e) {
      System.out.println("GEMINI ERROR: " + e.getMessage());
      throw new org.springframework.web.server.ResponseStatusException(

          org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
          "Assistant is busy, please try again");
    }

    String text = response.path("candidates").path(0)
        .path("content").path("parts").path(0).path("text").asString("{}");
    return mapper.readTree(text);
  }
}