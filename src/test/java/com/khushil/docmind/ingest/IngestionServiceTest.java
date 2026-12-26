package com.khushil.docmind.ingest;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IngestionServiceTest {

    private DocumentChunker chunker;
    private VectorStore vectorStore;
    private IngestedDocumentRepository repository;
    private IngestionService service;

    private final byte[] content = "Maker and checker must be different people.".getBytes(StandardCharsets.UTF_8);

    @BeforeEach
    void setUp() {
        chunker = mock(DocumentChunker.class);
        vectorStore = mock(VectorStore.class);
        repository = mock(IngestedDocumentRepository.class);
        service = new IngestionService(chunker, vectorStore, repository);
    }

    @Test
    @SuppressWarnings("unchecked")
    void storesChunksWithSourceAndPositionMetadata() {
        when(repository.existsBySha(anyString())).thenReturn(false);
        when(chunker.chunk(eq("policy.md"), any())).thenReturn(List.of(
            new Document("chunk one", Map.of()), new Document("chunk two", Map.of())));

        IngestResult result = service.ingest("policy.md", content);

        assertThat(result.chunks()).isEqualTo(2);
        assertThat(result.skippedAsDuplicate()).isFalse();
        ArgumentCaptor<List<Document>> captor = ArgumentCaptor.forClass(List.class);
        verify(vectorStore).add(captor.capture());
        List<Document> stored = captor.getValue();
        assertThat(stored).extracting(d -> d.getMetadata().get(IngestionService.META_SOURCE)).containsOnly("policy.md");
        assertThat(stored).extracting(d -> d.getMetadata().get(IngestionService.META_CHUNK_INDEX)).containsExactly(0, 1);
        verify(repository).save("policy.md", result.contentSha(), 2);
    }

    @Test
    void sameContentIsNeverEmbeddedTwice() {
        when(repository.existsBySha(IngestionService.sha256(content))).thenReturn(true);

        IngestResult result = service.ingest("policy-copy.md", content);

        assertThat(result.skippedAsDuplicate()).isTrue();
        verify(chunker, never()).chunk(anyString(), any());
        verify(vectorStore, never()).add(any());
        verify(repository, never()).save(anyString(), anyString(), anyInt());
    }

    @Test
    void rejectsEmptyFiles() {
        assertThatThrownBy(() -> service.ingest("empty.txt", new byte[0]))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("empty");
    }

    @Test
    void hashIsStableHexSha256() {
        assertThat(IngestionService.sha256("abc".getBytes(StandardCharsets.UTF_8)))
            .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }
}
