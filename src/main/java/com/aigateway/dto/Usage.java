package com.aigateway.dto;

/**
 * Token usage, OpenAI-shaped field names. Sourced directly from Ollama's
 * prompt_eval_count / eval_count - no separate tokenizer needed at this
 * stage. This is also the field this fake cost model (docs/DESIGN.md) will
 * multiply by $/1k rates in Phase 2.
 */
public record Usage(int promptTokens, int completionTokens, int totalTokens) {}
