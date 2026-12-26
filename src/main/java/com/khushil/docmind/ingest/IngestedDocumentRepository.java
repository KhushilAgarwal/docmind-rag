package com.khushil.docmind.ingest;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class IngestedDocumentRepository {

    private final JdbcTemplate jdbc;

    public IngestedDocumentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean existsBySha(String sha) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM ingested_document WHERE content_sha = ?", Integer.class, sha);
        return count != null && count > 0;
    }

    public void save(String source, String sha, int chunkCount) {
        jdbc.update(
            "INSERT INTO ingested_document (source, content_sha, chunk_count) VALUES (?, ?, ?) "
                + "ON CONFLICT (content_sha) DO NOTHING",
            source, sha, chunkCount);
    }

    public List<IngestedDocument> findAll() {
        return jdbc.query(
            "SELECT id, source, content_sha, chunk_count, ingested_at FROM ingested_document ORDER BY ingested_at DESC",
            (rs, i) -> new IngestedDocument(rs.getLong("id"), rs.getString("source"), rs.getString("content_sha"),
                rs.getInt("chunk_count"), rs.getObject("ingested_at", java.time.OffsetDateTime.class)));
    }
}
