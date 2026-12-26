package com.khushil.docmind.agent;

import java.util.List;

import com.khushil.docmind.ask.Retriever;
import com.khushil.docmind.ingest.IngestionService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class DocumentSearchTools {

    public record Passage(String source, String text) {
    }

    private final Retriever retriever;
    private final ToolCallRecorder recorder;

    public DocumentSearchTools(Retriever retriever, ToolCallRecorder recorder) {
        this.retriever = retriever;
        this.recorder = recorder;
    }

    @Tool(description = "Search the company documents (policies, runbooks, guides) and return the most relevant passages "
        + "with their source file. Use this for questions about rules, processes or how something works.")
    public List<Passage> searchDocuments(@ToolParam(description = "A short search query in plain English") String query) {
        recorder.record("searchDocuments(\"" + query + "\")");
        return retriever.retrieve(query).stream()
            .map(d -> new Passage(String.valueOf(d.getMetadata().get(IngestionService.META_SOURCE)), d.getText()))
            .toList();
    }
}
