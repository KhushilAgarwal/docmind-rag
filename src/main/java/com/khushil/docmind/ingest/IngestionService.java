package com.khushil.docmind.ingest;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

/**
 * Idempotent ingestion: a file is identified by the SHA-256 of its bytes, so uploading the same file twice
 * never creates duplicate embeddings. Every chunk keeps its source file and position for citations.
 */
@Service
public class IngestionService {

    public static final String META_SOURCE = "source";
    public static final String META_CHUNK_INDEX = "chunk_index";
    public static final String META_DOC_SHA = "doc_sha";

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final DocumentChunker chunker;
    private final VectorStore vectorStore;
    private final IngestedDocumentRepository repository;

    public IngestionService(DocumentChunker chunker, VectorStore vectorStore, IngestedDocumentRepository repository) {
        this.chunker = chunker;
        this.vectorStore = vectorStore;
        this.repository = repository;
    }

    public IngestResult ingest(String source, byte[] content) {
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("File '" + source + "' is empty");
        }
        String sha = sha256(content);
        if (repository.existsBySha(sha)) {
            log.info("Skipping {}: identical content already ingested", source);
            return new IngestResult(source, sha, 0, true);
        }

        List<Document> chunks = chunker.chunk(source, content);
        List<Document> enriched = new ArrayList<>(chunks.size());
        for (int i = 0; i < chunks.size(); i++) {
            Document chunk = chunks.get(i);
            Map<String, Object> metadata = new HashMap<>(chunk.getMetadata());
            metadata.put(META_SOURCE, source);
            metadata.put(META_CHUNK_INDEX, i);
            metadata.put(META_DOC_SHA, sha);
            enriched.add(new Document(chunk.getText(), metadata));
        }

        vectorStore.add(enriched);
        repository.save(source, sha, enriched.size());
        log.info("Ingested {} as {} chunks", source, enriched.size());
        return new IngestResult(source, sha, enriched.size(), false);
    }

    public List<IngestedDocument> list() {
        return repository.findAll();
    }

    static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

}
