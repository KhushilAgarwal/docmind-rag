package com.khushil.docmind.ingest;

import java.util.List;

import com.khushil.docmind.config.DocMindProperties;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;

/** Parses any supported file (PDF, DOCX, Markdown, text) with Apache Tika and splits it into token-sized chunks. */
@Component
public class DocumentChunker {

    private final TokenTextSplitter splitter;

    public DocumentChunker(DocMindProperties properties) {
        this.splitter = TokenTextSplitter.builder()
            .withChunkSize(properties.ingest().chunkSize())
            .withMinChunkSizeChars(100)
            .withKeepSeparator(true)
            .build();
    }

    public List<Document> chunk(String filename, byte[] content) {
        ByteArrayResource resource = new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
        List<Document> parsed = new TikaDocumentReader(resource).read();
        return splitter.apply(parsed);
    }
}
