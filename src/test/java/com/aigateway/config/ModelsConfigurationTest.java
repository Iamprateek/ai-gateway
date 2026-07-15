package com.aigateway.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = "ollama.base-url=http://localhost:11434")
class ModelsConfigurationTest {

    @Autowired
    private Models models;

    @Test
    void loadsModelsAndNestedConfiguration() {
        assertThat(models.getModels()).hasSize(3);

        Model llama = models.getModels().get(0);
        assertThat(llama.getName()).isEqualTo("llama3.2:3b");
        assertThat(llama.getBackend()).isEqualTo("llama3-2");
        assertThat(llama.isEnabled()).isTrue();
        assertThat(llama.getMaxTokens()).isEqualTo(8192);
        assertThat(llama.getContextWindow()).isEqualTo(8192);
        assertThat(llama.getPricing().getInputCostPerMTok()).isEqualTo(0.00075);
        assertThat(llama.getLatency().getAvgLatencyMs()).isEqualTo(250);
    }
}
