package com.colegio.asistente.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Llama a la API de Anthropic (Claude) para generar la respuesta del asistente. */
@Component
public class ClaudeClient {

    private final RestClient http = RestClient.create();
    private final String apiKey;
    private final String model;

    public ClaudeClient(@Value("${anthropic.api-key:}") String apiKey,
                        @Value("${anthropic.model}") String model) {
        this.apiKey = apiKey;
        this.model = model;
    }

    public boolean disponible() { return apiKey != null && !apiKey.isBlank(); }

    @SuppressWarnings("unchecked")
    public String preguntar(String instrucciones, String pregunta) {
        Map<String, Object> body = Map.of(
                "model", model,
                "max_tokens", 800,
                "system", instrucciones,
                "messages", List.of(Map.of("role", "user", "content", pregunta)));

        Map<String, Object> resp = http.post()
                .uri("https://api.anthropic.com/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        List<Map<String, Object>> contenido = (List<Map<String, Object>>) resp.get("content");
        return contenido.stream()
                .filter(c -> "text".equals(c.get("type")))
                .map(c -> String.valueOf(c.get("text")))
                .collect(Collectors.joining("\n"));
    }
}
