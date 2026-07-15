package com.aigateway.config;

import lombok.Data;

@Data
public class Latency {
    private int avgLatencyMs;
    private int p99LatencyMs;
    private int throughput;
}