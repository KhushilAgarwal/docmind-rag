package com.khushil.docmind.ask;

import java.util.List;

import com.khushil.docmind.config.DocMindProperties;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

/** Thin wrapper over the vector store so retrieval settings live in one place. */
@Component
public class Retriever {

    private final VectorStore vectorStore;
    private final DocMindProperties properties;

    public Retriever(VectorStore vectorStore, DocMindProperties properties) {
        this.vectorStore = vectorStore;
        this.properties = properties;
    }

    public List<Document> retrieve(String query) {
        return retrieve(query, properties.retrieval().topK(), properties.retrieval().similarityThreshold());
    }

    public List<Document> retrieve(String query, int topK, double threshold) {
        SearchRequest request = SearchRequest.builder()
            .query(query)
            .topK(topK)
            .similarityThreshold(threshold)
            .build();
        List<Document> results = vectorStore.similaritySearch(request);
        return results == null ? List.of() : results;
    }
}
