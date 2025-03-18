package com.melon.config.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author: melon
 * @description: TODO
 * @date: 2025/3/18 10:57
 */
@Data
@Configuration
public class ZhipuProperties {
    @Value("${langchain4j.chat.openai.api-key}")
    private String apiKey;

    @Value("${langchain4j.chat.openai.model-name}")
    private String modelName;

    @Value("${langchain4j.chat.openai.temperature}")
    private Double temperature;

    @Value("${langchain4j.chat.openai.max-tokens}")
    private Integer maxTokens;

    @Value("${langchain4j.chat.openai.base-url}")
    private String baseUrl;
}
