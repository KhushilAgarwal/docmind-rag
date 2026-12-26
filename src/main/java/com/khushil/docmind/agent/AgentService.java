package com.khushil.docmind.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Agentic mode: the model decides per question whether to search documents, query tickets, or both,
 * using Spring AI tool calling. The tools are read-only by design.
 */
@Service
public class AgentService {

    static final String SYSTEM_PROMPT = """
        You are DocuMind, an operations assistant with two tools:
        - searchDocuments: company policies, runbooks and guides.
        - listTickets / ticketCounts: live support-ticket data.
        Choose the tool(s) that fit the question; you may use both, for example to check open tickets
        and then look up the runbook for them. Base every statement on tool results, name the source file
        when you use a document, and say so if the tools do not have the answer.
        """;

    private final ChatClient chatClient;
    private final DocumentSearchTools documentTools;
    private final TicketTools ticketTools;
    private final ToolCallRecorder recorder;

    public AgentService(ChatClient chatClient, DocumentSearchTools documentTools, TicketTools ticketTools,
            ToolCallRecorder recorder) {
        this.chatClient = chatClient;
        this.documentTools = documentTools;
        this.ticketTools = ticketTools;
        this.recorder = recorder;
    }

    public AgentResponse ask(String question) {
        long start = System.currentTimeMillis();
        recorder.drain();
        String answer = chatClient.prompt()
            .system(SYSTEM_PROMPT)
            .user(question)
            .tools(documentTools, ticketTools)
            .call()
            .content();
        return new AgentResponse(answer, recorder.drain(), System.currentTimeMillis() - start);
    }
}
