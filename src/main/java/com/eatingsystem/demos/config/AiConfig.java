package com.eatingsystem.demos.config;

import com.alibaba.dashscope.aigc.generation.GenerationParam;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spring.ai")
public class AiConfig {

    /**
     * 普通AI配置
     */
    @Value("${spring.ai.dashscope.api-key.key1}")
    private String apiKey;

    @Value("${spring.ai.dashscope.chat.options.model.model1}")
    private String modelName;

    /**
     * RAG配置
     */
    @Value("${langchain4j.community.dashscope.api-key}")
    private String ragApiKey;

    @Value("${langchain4j.community.dashscope.chat-model.model-name}")
    private String ragModelName;

    @Value("${langchain4j.community.dashscope.embedding-model.model-name}")
    private String embbingModelName;


    /**
     * 普通AI调用接口
     * @return
     */
    @Bean
    public GenerationParam generationParam() {
        return GenerationParam.builder()
                // 若没有配置环境变量，请用阿里云百炼API Key将下行替换为：.apiKey("sk-xxx")
                .apiKey(apiKey)
                // 模型列表：https://help.aliyun.com/zh/model-studio/getting-started/models
                .model(modelName)
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();
    }

    /**
     * RAG配置
     * @return
     */
    @Bean
    public ChatLanguageModel dashScopeChatModel() {
        return QwenChatModel.builder()
                .apiKey(ragApiKey)
                .modelName(ragModelName)
                .temperature(0.3F)
                .topP(0.9)
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        return QwenEmbeddingModel.builder()
                .apiKey(ragApiKey)
                .modelName(embbingModelName)
                .build();
    }
}
