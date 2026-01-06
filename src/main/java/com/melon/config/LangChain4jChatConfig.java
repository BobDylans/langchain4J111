package com.melon.config;

import com.melon.config.properties.OllamaProperties;
import com.melon.config.properties.ZhipuProperties;
import com.melon.config.properties.DeepseekProperties;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

import java.time.Duration;

/**
 * LangChain4j配置类
 * @author melon
 */
@Configuration
@Import(value = {OllamaProperties.class, ZhipuProperties.class, DeepseekProperties.class})
public class LangChain4jChatConfig {
    /**
     * 配置Ollama聊天模型
     *
     * @return ChatLanguageModel
     */
    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "langchain4j.chat",name = "enable", havingValue = "ollama")
    public ChatLanguageModel chatLanguageModelOllama(OllamaProperties ollamaProperties) {
        return OllamaChatModel.builder()
                .baseUrl(ollamaProperties.getOllamaBaseUrl())
                .modelName(ollamaProperties.getOllamaModelName())
                .timeout(ollamaProperties.getOllamaTimeout())
                .temperature(ollamaProperties.getOllamaTemperature())
                .build();
    }

    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "langchain4j.chat",name = "enable", havingValue = "zhipu")
    public ChatLanguageModel chatLanguageModelZhipu(ZhipuProperties zhipuProperties) {
        // 创建OpenAI兼容的模型
        return OpenAiChatModel.builder()
                .apiKey(zhipuProperties.getApiKey())
                .modelName(zhipuProperties.getModelName())
                .temperature(zhipuProperties.getTemperature())
                .maxTokens(zhipuProperties.getMaxTokens())
                .baseUrl(zhipuProperties.getBaseUrl())
                .timeout(Duration.ofSeconds(60))
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "langchain4j.chat",name = "enable", havingValue = "deepseek")
    public ChatLanguageModel chatLanguageModelDeepseek(DeepseekProperties deepseekProperties) {
        return OpenAiChatModel.builder()
                .apiKey(deepseekProperties.getApiKey())
                .modelName(deepseekProperties.getModelName())
                .temperature(deepseekProperties.getTemperature())
                .maxTokens(deepseekProperties.getMaxTokens())
                .baseUrl(deepseekProperties.getBaseUrl())
                .timeout(Duration.ofSeconds(60))
                .logRequests(true)
                .logResponses(true)
                .build();
    }
} 