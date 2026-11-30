package com.genai.java.spring.Rag.promptContext;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.rag")
public class RagConfigData {
    private boolean forceRebuild;
    private int topK;
    private double similarityThreshold;
    private ChunkProperties chunk = new ChunkProperties();

    @Data
    public static class ChunkProperties{
        private int size;
        private int minChunkSize;
        private int minChunkToEmbed;
        private int maxNumChunks;
        private boolean keepSeperator;
    }

}
