-- Tracks every ingested file by content hash so the same file is never embedded twice.
CREATE TABLE IF NOT EXISTS ingested_document (
    id          BIGSERIAL PRIMARY KEY,
    source      TEXT        NOT NULL,
    content_sha CHAR(64)    NOT NULL UNIQUE,
    chunk_count INT         NOT NULL,
    ingested_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Structured data the agent can query through a read-only, parameterised tool.
CREATE TABLE IF NOT EXISTS support_ticket (
    id         BIGSERIAL PRIMARY KEY,
    title      TEXT        NOT NULL,
    status     TEXT        NOT NULL CHECK (status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED')),
    priority   TEXT        NOT NULL CHECK (priority IN ('P1', 'P2', 'P3')),
    service    TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
