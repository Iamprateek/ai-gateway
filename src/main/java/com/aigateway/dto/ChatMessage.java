package com.aigateway.dto;

/**
 * OpenAI-compatible message shape. Reused as-is for the Ollama request body -
 * Ollama's /api/chat happens to accept the same {role, content} pair, so no
 * translation layer is needed yet. That will change once routing needs to
 * inject per-provider quirks (Phase 1) - kept simple here on purpose.
 */
public record ChatMessage(String role, String content) {}
