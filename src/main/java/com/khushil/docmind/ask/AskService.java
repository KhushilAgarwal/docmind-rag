package com.khushil.docmind.ask;

import java.util.ArrayList;
import java.util.List;

import com.khushil.docmind.ingest.IngestionService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

/**
 * Retrieval-augmented question answering with numbered citations.
 * If nothing relevant is retrieved the service answers "not found" without calling the model,
 * which removes the main source of hallucinated answers and saves an LLM call.
 */
@Service
public class AskService {

    static final String NOT_FOUND = "I could not find this in the uploaded documents.";

    static final String SYSTEM_PROMPT = """
        You are DocuMind, an assistant that answers ONLY from the numbered context passages.
        Rules:
        - Cite every fact with the passage number in square brackets, for example [1] or [2][3].
        - If the passages do not contain the answer, reply exactly: "%s"
        - Keep the answer short and factual. Do not use outside knowledge.
        """.formatted(NOT_FOUND);

    private static final int SNIPPET_LENGTH = 220;

    private final Retriever retriever;
    private final ChatClient chatClient;

    public AskService(Retriever retriever, ChatClient chatClient) {
        this.retriever = retriever;
        this.chatClient = chatClient;
    }

    public AnswerResponse ask(String question) {
        long start = System.currentTimeMillis();
        List<Document> documents = retriever.retrieve(question);
        if (documents.isEmpty()) {
            return new AnswerResponse(NOT_FOUND, false, List.of(), System.currentTimeMillis() - start);
        }

        List<Citation> citations = toCitations(documents);
        String answer = chatClient.prompt()
            .system(SYSTEM_PROMPT)
            .user(buildUserMessage(question, documents))
            .call()
            .content();

        return new AnswerResponse(answer, true, citations, System.currentTimeMillis() - start);
    }

    static String buildUserMessage(String question, List<Document> documents) {
        StringBuilder sb = new StringBuilder("Context passages:\n");
        for (int i = 0; i < documents.size(); i++) {
            Document d = documents.get(i);
            sb.append('[').append(i + 1).append("] (")
                .append(d.getMetadata().getOrDefault(IngestionService.META_SOURCE, "unknown"))
                .append(")\n")
                .append(d.getText().strip())
                .append("\n\n");
        }
        sb.append("Question: ").append(question);
        return sb.toString();
    }

    static List<Citation> toCitations(List<Document> documents) {
        List<Citation> citations = new ArrayList<>(documents.size());
        for (int i = 0; i < documents.size(); i++) {
            Document d = documents.get(i);
            Object chunkIndex = d.getMetadata().getOrDefault(IngestionService.META_CHUNK_INDEX, -1);
            citations.add(new Citation(
                i + 1,
                String.valueOf(d.getMetadata().getOrDefault(IngestionService.META_SOURCE, "unknown")),
                chunkIndex instanceof Number n ? n.intValue() : Integer.parseInt(chunkIndex.toString()),
                d.getScore() == null ? 0.0 : Math.round(d.getScore() * 1000) / 1000.0,
                snippet(d.getText())));
        }
        return citations;
    }

    private static String snippet(String text) {
        String flat = text.replaceAll("\\s+", " ").strip();
        return flat.length() <= SNIPPET_LENGTH ? flat : flat.substring(0, SNIPPET_LENGTH) + "...";
    }
}
