package com.melon.config;

import com.melon.config.properties.OllamaProperties;
import com.melon.config.properties.ZhipuProperties;
import com.melon.config.properties.DeepseekProperties;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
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
public class LangChain4jStreamConfig {
    /**
     * 配置Ollama聊天模型
     *
     * @return ChatLanguageModel
     */

    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "langchain4j.chat",name = "enable", havingValue = "ollama")
    public StreamingChatLanguageModel streamLanguageModelOllama(OllamaProperties ollamaProperties) {
        return OllamaStreamingChatModel.builder()
                .baseUrl(ollamaProperties.getOllamaBaseUrl())
                .temperature(ollamaProperties.getOllamaTemperature())
                .logRequests(true)
                .logResponses(true)
                .modelName(ollamaProperties.getOllamaModelName())
                .build();
    }


    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "langchain4j.chat",name = "enable", havingValue = "zhipu")
    public StreamingChatLanguageModel streamLanguageModelZhipu(ZhipuProperties zhipuProperties) {
        // 创建OpenAI兼容的模型
        return OpenAiStreamingChatModel.builder()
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
    public StreamingChatLanguageModel streamLanguageModelDeepseek(DeepseekProperties deepseekProperties) {
        return OpenAiStreamingChatModel.builder()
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