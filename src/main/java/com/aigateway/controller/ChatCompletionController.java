package com.aigateway.controller;

import com.aigateway.client.OllamaChatResponse;
import com.aigateway.client.OllamaClient;
import com.aigateway.dto.ChatCompletionRequest;
import com.aigateway.dto.ChatCompletionResponse;
import com.aigateway.dto.Choice;
import com.aigateway.dto.Usage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * v0.1 - the dumbest possible proxy. One endpoint, one hardcoded model,
 * zero middleware: no auth, no quota, no cache, no routing, no retries.
 * Everything below MODEL is deliberately naive - each of auth/quota/cache/
 * router/failover/accounting arrives as its own commit in a later milestone
 * (docs/GIT_HYGIENE.md tag scheme), not bundled in here.
 */
@RestController
public class ChatCompletionController {

    // Hardcoded on purpose - this constant is what Phase 1 routing replaces.
    private static final String MODEL = "llama3.2:3b";

    private final OllamaClient ollamaClient;

    public ChatCompletionController(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    @PostMapping("/v1/chat/completions")
    public ChatCompletionResponse chatCompletions(@RequestBody ChatCompletionRequest request) {
        OllamaChatResponse ollamaResponse = ollamaClient.chat(MODEL, request.messages());

        int promptTokens = ollamaResponse.promptEvalCount() != null ? ollamaResponse.promptEvalCount() : 0;
        int completionTokens = ollamaResponse.evalCount() != null ? ollamaResponse.evalCount() : 0;

        return new ChatCompletionResponse(
                "chatcmpl-" + UUID.randomUUID(),
                "chat.completion",
                MODEL,
                List.of(new Choice(0, ollamaResponse.message(), "stop")),
                new Usage(promptTokens, completionTokens, promptTokens + completionTokens)
        );
    }
}
