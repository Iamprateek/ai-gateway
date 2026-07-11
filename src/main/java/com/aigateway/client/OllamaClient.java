package com.aigateway.client;

import com.aigateway.dto.ChatMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Blocking client on purpose: v0.1 is one request in, one request out, no
 * concurrency requirement yet. RestClient (sync) over WebClient (reactive) -
 * reactive buys nothing until there's real fan-out (parallel provider calls,
 * streaming) which arrives in later phases. Don't reach for reactive plumbing
 * before there's a concurrency problem to justify it.
 *
 * Base URL is profile-driven (application-local.yml vs application-docker.yml)
 * so this class never changes when the gateway itself gets containerized at
 * a milestone tag - see docs/DESIGN.md, "Runtime topology".
 */
@Component
public class OllamaClient {

    private final RestClient restClient;

    public OllamaClient(@Value("${ollama.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public OllamaChatResponse chat(String model, List<ChatMessage> messages) {
        OllamaChatRequest request = new OllamaChatRequest(model, messages, false);
        return restClient.post()
                .uri("/api/chat")
                .body(request)
                .retrieve()
                .body(OllamaChatResponse.class);
    }
}
