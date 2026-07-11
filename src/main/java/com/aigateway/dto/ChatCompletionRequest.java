package com.aigateway.dto;

import java.util.List;

/**
 * OpenAI-compatible request shape (POST /v1/chat/completions).
 * v0.1 ignores the `model` field and always targets llama3.2:3b -
 * see ChatCompletionController.MODEL. Routing on this field arrives in Phase 1.
 */
public record ChatCompletionRequest(String model, List<ChatMessage> messages) {}
