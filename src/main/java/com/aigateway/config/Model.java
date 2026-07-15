package com.aigateway.config;

import lombok.Data;

@Data
public class Model {
    private String name;
    private String backend;
    private boolean enabled;
    private int maxTokens;
    private int contextWindow;
    private String size;
    private Pricing pricing;
    private Latency latency;
}

