package com.khushil.docmind.ingest;

public record IngestResult(String source, String contentSha, int chunks, boolean skippedAsDuplicate) {
}
