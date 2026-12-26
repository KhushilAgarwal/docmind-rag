package com.khushil.docmind.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "docmind")
public record DocMindProperties(Retrieval retrieval, Ingest ingest) {

    public record Retrieval(int topK, double similarityThreshold) {
    }

    public record Ingest(int chunkSize, boolean loadSamplesOnStartup) {
    }
}
