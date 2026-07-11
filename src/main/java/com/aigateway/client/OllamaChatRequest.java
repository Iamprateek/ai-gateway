package com.aigateway.client;

import com.aigateway.dto.ChatMessage;

import java.util.List;

/**
 * Ollama's native chat request shape. stream=false always, for now - streaming
 * responses (SSE) are a real feature LiteLLM has to handle carefully
 * (see docs/PITCH.md research notes); deferred until it's actually needed.
 */
public record OllamaChatRequest(String model, List<ChatMessage> messages, boolean stream) {}
