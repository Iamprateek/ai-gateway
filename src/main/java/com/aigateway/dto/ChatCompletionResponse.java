package com.aigateway.dto;

import java.util.List;

public record ChatCompletionResponse(
        String id,
        String object,
        String model,
        List<Choice> choices,
        Usage usage
) {}
