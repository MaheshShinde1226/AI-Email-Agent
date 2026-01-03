package com.ai.email.agent.config;


import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class OpenAIConfig {
    @Value("${openai.api-key}")
    private String apiKey;

    @Value("${openai.model}")
    private String model;
}
