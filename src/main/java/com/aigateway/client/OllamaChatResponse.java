package com.aigateway.client;

import com.aigateway.dto.ChatMessage;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Ollama's native chat response shape. Ollama uses snake_case JSON keys
 * (prompt_eval_count, eval_count) - mapped explicitly since Jackson's default
 * naming strategy is camelCase. @JsonIgnoreProperties covers the several
 * other fields Ollama returns (total_duration, load_duration, etc.) that
 * aren't needed yet.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OllamaChatResponse(
        String model,
        ChatMessage message,
        boolean done,
        @JsonProperty("prompt_eval_count") Integer promptEvalCount,
        @JsonProperty("eval_count") Integer evalCount
) {}
