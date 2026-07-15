package com.aigateway.config;

import lombok.Data;

@Data
public class Route {
    private String id;
    private String url;
    private String model;
    private long timeout;
}
