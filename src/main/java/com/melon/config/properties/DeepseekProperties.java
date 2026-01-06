package com.melon.config.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author: melon
 * @description: DeepSeek API配置属性
 * @date: 2025/3/18 10:57
 */
@Data
@Configuration
public class DeepseekProperties {
    @Value("${langchain4j.chat.deepseek.api-key}")
    private String apiKey;

    @Value("${langchain4j.chat.deepseek.model-name}")
    private String modelName;

    @Value("${langchain4j.chat.deepseek.temperature}")
    private Double temperature;

    @Value("${langchain4j.chat.deepseek.max-tokens}")
    private Integer maxTokens;

    @Value("${langchain4j.chat.deepseek.base-url}")
    private String baseUrl;
}
