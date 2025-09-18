package com.eatingsystem.demos.config;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class AiRagConfig {
    private final ResourcePatternResolver resourceResolver;

    public AiRagConfig(ResourcePatternResolver resourceResolver) {
        this.resourceResolver = resourceResolver;
    }

    @Bean
    public List<Document> loadMarkdownDocuments() throws IOException {
        Resource[] resources = resourceResolver.getResources("classpath:documents/**/*.md");
        List<Document> documents = new ArrayList<>();

        for (Resource resource : resources) {
            try {
                Path path = Paths.get(resource.getURI());
                Document document = FileSystemDocumentLoader.loadDocument(path);
                documents.add(document);
            } catch (Exception e) {
                // 如果无法加载某个文档，记录错误但继续处理其他文档
                System.err.println("无法加载文档: " + resource.getFilename() + ", 错误: " + e.getMessage());
            }
        }

        return documents;
    }

    // 基于内存的向量数据库
    @Bean
    public EmbeddingStore<TextSegment> embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    // 内容检索器
    @Bean
    public ContentRetriever contentRetriever(
            EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingModel dashScopeEmbeddingModel
    ) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(dashScopeEmbeddingModel)
                .maxResults(5)
                .dynamicMinScore(query -> 0.6)
                .build();
    }
}
