package com.khushil.docmind.ingest;

import java.time.OffsetDateTime;

public record IngestedDocument(long id, String source, String contentSha, int chunkCount, OffsetDateTime ingestedAt) {
}
