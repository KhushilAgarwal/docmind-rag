# DocuMind: Agentic RAG Assistant (Java 21 · Spring Boot 4 · Spring AI · pgvector)

DocuMind answers questions about your documents **with numbered citations** and refuses to guess when the
documents do not contain the answer. In **agent mode** the model decides on its own whether to search the
documents, query live support-ticket data through a safe SQL tool, or combine both.

Everything runs locally and free: PostgreSQL + pgvector for vectors, Ollama for the LLM and embeddings.

```mermaid
flowchart LR
    U[Client] -->|POST /api/documents| I[IngestionService]
    I -->|SHA-256 dedupe| R[(ingested_document)]
    I -->|Tika parse + token chunks| E[Ollama embeddings<br/>nomic-embed-text]
    E --> V[(pgvector<br/>HNSW, cosine)]

    U -->|POST /api/ask| A[AskService]
    A -->|top-k + threshold| V
    A -->|nothing relevant| N[Not found:<br/>no LLM call]
    A -->|numbered passages| L[Ollama chat<br/>qwen2.5:3b]
    L --> C[Answer + citations]

    U -->|POST /api/agent/ask| G[AgentService]
    G -->|tool calling| T1[searchDocuments]
    G -->|tool calling| T2[listTickets / ticketCounts]
    T1 --> V
    T2 --> P[(support_ticket<br/>read-only, parameterised)]
```

## Features

| Feature | How it works |
|---|---|
| **Grounded answers with citations** | Retrieved chunks are numbered `[1]..[k]` in the prompt; the model must cite them. The API returns each citation's source file, chunk index, similarity score and snippet. |
| **No-answer guard** | If no chunk passes the similarity threshold, the API answers "not found" **without calling the LLM**. This prevents hallucinated answers and saves a model call. |
| **Idempotent ingestion** | Files are keyed by the SHA-256 of their bytes, so uploading the same file twice never creates duplicate embeddings. Supports PDF, DOCX, Markdown and text through Apache Tika. |
| **Agentic tool calling** | Spring AI `@Tool` methods let the model choose between document search and ticket queries per question, and the response lists the tools it used. |
| **Safe SQL tool** | The model never writes SQL. It can only pass filter values, which are checked against allow-lists and bound as parameters, and results are capped at 20 rows. |
| **Retrieval evaluation** | `GET /api/eval/retrieval?k=4` runs a labelled set of 30 questions and reports **hit rate@k** and **MRR**, so you can measure changes to chunk size, threshold or embedding model. |

## Quick start

```bash
docker compose up -d                                   # PostgreSQL+pgvector on :5433, Ollama on :11434
docker compose exec ollama ollama pull nomic-embed-text
docker compose exec ollama ollama pull qwen2.5:3b
mvn spring-boot:run                                    # loads the sample documents on startup
```

### Ask a question (RAG with citations)

```bash
curl -s localhost:8080/api/ask -H 'Content-Type: application/json' \
  -d '{"question":"Can the same person create and approve a payment?"}'
```

### Ask the agent (tool calling across documents and tickets)

```bash
curl -s localhost:8080/api/agent/ask -H 'Content-Type: application/json' \
  -d '{"question":"Are there open P1 tickets, and what does the runbook say about P1 response time?"}'
```

### Upload your own document

```bash
curl -s -F file=@handbook.pdf localhost:8080/api/documents
```

### Measure retrieval quality

```bash
curl -s 'localhost:8080/api/eval/retrieval?k=4'
```

## Results (measured locally, Dec 2026)

Setup: 7 sample documents (policies, runbooks, guides with overlapping topics) split into 13 chunks of
about 120 tokens; `nomic-embed-text` embeddings; `qwen2.5:3b` chat model; similarity threshold 0.55.

| Metric | Result |
|---|---|
| Retrieval hit rate@1 (30 labelled questions) | **0.90** |
| Retrieval hit rate@3 | **1.00** |
| Mean reciprocal rank (k=3) | **0.944** |
| Answerable questions answered with grounding | **30 / 30** (27 with inline `[n]` citations) |
| Out-of-scope questions refused | **10 / 10**: 9 stopped by the retrieval guard with no LLM call, 1 refused by the grounded prompt |
| Median latency, grounded answer | ~1.0 s on a laptop CPU |
| Median latency, refused question | **17 ms** (no model call) |
| Re-uploading an identical file | skipped as duplicate, 0 new embeddings |

Agent example: for *"Are there any open P1 tickets? And how fast must we respond to a P1?"* the model
called `listTickets(status=OPEN, priority=P1)` and then `searchDocuments("P1 response time")`, and combined
both into one answer.

## Design decisions

- **Similarity threshold before generation.** Refusing early is cheaper and safer than asking the model to
  refuse. The threshold (`docmind.retrieval.similarity-threshold`) is tuned with the evaluation endpoint.
- **Tools instead of text-to-SQL.** Letting a model write SQL against a database is a security risk.
  Typed, allow-listed tool parameters give the agent the data access it needs and nothing more.
- **Content hash as the ingestion key.** This makes re-runs and retries safe, the same idempotency idea
  used in payment and webhook processing.
- **Local models by default.** Ollama keeps the project free and private. Switching to a hosted model is a
  dependency and configuration change in Spring AI.

## Tests

```bash
mvn test
```

The unit tests cover deduplication, citation mapping, the no-answer guard (verifies the model is never
called), SQL-tool input validation (including an injection attempt), and the evaluation metrics.

## Tech stack

Java 21 · Spring Boot 4.2 · Spring AI 2.1 · PostgreSQL 16 + pgvector (HNSW) · Ollama (qwen2.5:3b, nomic-embed-text)
· Apache Tika · JUnit 5 · Mockito · Docker Compose · GitHub Actions
