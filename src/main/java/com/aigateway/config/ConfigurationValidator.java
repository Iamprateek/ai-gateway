package com.aigateway.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class ConfigurationValidator implements CommandLineRunner {

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired(required = false)
    private Routes routes;

    @Autowired(required = false)
    private Models models;

    @Override
    public void run(String... args) throws Exception {
        log.info("Validating application configuration...");

        boolean isValid = true;

        if (routes == null || routes.getRoutes() == null || routes.getRoutes().isEmpty()) {
            log.error("Routes configuration is missing or empty");
            isValid = false;
        } else {
            log.info("Routes configuration loaded: {} routes found", routes.getRoutes().size());
        }

        if (models == null || models.getModels() == null || models.getModels().isEmpty()) {
            log.error("Models configuration is missing or empty");
            isValid = false;
        } else {
            log.info("Models configuration loaded: {} models found", models.getModels().size());
        }

        if (!isValid) {
            log.error("Configuration validation failed. Shutting down application gracefully.");
            SpringApplication.exit(applicationContext, () -> 1);
        }

        log.info("Configuration validation passed.");
    }
}
