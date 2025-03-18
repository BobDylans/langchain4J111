package com.melon.config;

import com.melon.config.properties.OllamaEmbeddingProperties;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

/**
 * LangChain4j配置类
 * @author melon
 */
@Configuration
@Import(value = {OllamaEmbeddingProperties.class})
public class LangChain4jEmbeddingConfig {
    /**
     * 配置Ollama Embedding模型
     *
     * @return ChatLanguageModel
     */
    @Bean
    @Primary
    @ConditionalOnProperty(prefix = "langchain4j.embedding",name = "enable", havingValue = "ollama")
    public EmbeddingModel embeddingLanguageModel(OllamaEmbeddingProperties ollamaProperties) {
        return OllamaEmbeddingModel.builder()
                .baseUrl(ollamaProperties.getOllamaBaseUrl())
                .modelName(ollamaProperties.getOllamaModelName())
                .timeout(ollamaProperties.getOllamaTimeout())
                .build();
    }
} 