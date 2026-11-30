package com.genai.java.spring.Rag.promptContext;

import groovy.util.logging.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configuration
public class RagSimpleConfiguration {
    private static final String FILES_PATH = "classpath:rag/*.md";
    private static final String VECTOR_STORE_PATH = "src/main/resources/rag/vector-store/vector.json";
    private static final Logger log = LoggerFactory.getLogger(RagSimpleConfiguration.class);

    @Bean
    public TokenTextSplitter tokenTextSplitter(RagConfigData ragConfigData) {
        return TokenTextSplitter.builder()
                .withChunkSize(ragConfigData.getChunk().getSize())
                .withMinChunkSizeChars(ragConfigData.getChunk().getMinChunkSize())
                .withMinChunkLengthToEmbed(ragConfigData.getChunk().getMinChunkToEmbed())
                .withMaxNumChunks(ragConfigData.getChunk().getMaxNumChunks())
               // .withKeepSeperator(ragConfigData.getChunk().isKeepSeperator())
                .build();
    }
    @Bean
    public SimpleVectorStore simpleVectorStore(@Qualifier("openAiEmbeddingModel") EmbeddingModel embeddingModel,
                                               TokenTextSplitter tokenTextSplitter,
                                               RagConfigData ragConfigData) throws IOException {

        var simpleVectorStore = SimpleVectorStore.builder(embeddingModel).build();
        File vectorStoreFile = new File(VECTOR_STORE_PATH);
        if (vectorStoreFile.getParentFile() != null) {
            vectorStoreFile.getParentFile().mkdirs();
        }
        if (vectorStoreFile.exists() && !ragConfigData.isForceRebuild()) {
            log.info("Vector store file exists, loading from: {}", VECTOR_STORE_PATH);
            simpleVectorStore.load(vectorStoreFile);
            return simpleVectorStore;
        }

        log.info("Building new vector store at: {}", VECTOR_STORE_PATH);

        // 1. Read your documents
        var documents = loadDocuments();
        // 2. Split documents using your injected TokenTextSplitter
        var chunks = tokenTextSplitter.apply(documents);
        // 3. Add chunks to the vector store and save to disk
        simpleVectorStore.add(chunks);
        simpleVectorStore.save(vectorStoreFile);
        return simpleVectorStore;
    }

    private List<Document> loadDocuments() throws IOException {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources(FILES_PATH);

        List<Document> documents = new ArrayList<>();
        for (Resource resource : resources) {
            TextReader reader = new TextReader(resource);
            String filename = resource.getFilename() != null ? resource.getFilename().replace(".md", "") : "unknown";

            reader.getCustomMetadata().put("category", filename);
            reader.getCustomMetadata().put("access_level", "public");
            reader.getCustomMetadata().put("version", "2026.01");

            documents.addAll(reader.read());
        }
        return documents;
    }
}
