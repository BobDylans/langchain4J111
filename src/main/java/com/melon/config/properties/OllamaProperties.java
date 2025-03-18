package com.melon.config.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * @author: melon
 * @description: TODO
 * @date: 2025/3/18 10:57
 */
@Data
@Configuration
public class OllamaProperties {

    @Value("${langchain4j.chat.ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${langchain4j.chat.ollama.model-name}")
    private String ollamaModelName;

    @Value("${langchain4j.chat.ollama.timeout}")
    private Duration ollamaTimeout;

    @Value("${langchain4j.chat.ollama.temperature}")
    private Double ollamaTemperature;
}
