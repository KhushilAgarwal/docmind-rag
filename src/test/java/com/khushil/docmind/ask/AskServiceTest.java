package com.khushil.docmind.ask;

import java.util.List;
import java.util.Map;

import com.khushil.docmind.ingest.IngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AskServiceTest {

    private final Retriever retriever = mock(Retriever.class);
    private final ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
    private final AskService service = new AskService(retriever, chatClient);

    @Test
    void answersNotFoundWithoutCallingTheModelWhenNothingIsRetrieved() {
        when(retriever.retrieve("What is the wifi password?")).thenReturn(List.of());

        AnswerResponse response = service.ask("What is the wifi password?");

        assertThat(response.grounded()).isFalse();
        assertThat(response.answer()).isEqualTo(AskService.NOT_FOUND);
        assertThat(response.citations()).isEmpty();
        verifyNoInteractions(chatClient);
    }

    @Test
    void returnsModelAnswerWithNumberedCitations() {
        Document first = Document.builder()
            .text("Every payment needs a maker and a checker.")
            .metadata(Map.of(IngestionService.META_SOURCE, "payments-policy.md", IngestionService.META_CHUNK_INDEX, 0))
            .score(0.91234)
            .build();
        Document second = Document.builder()
            .text("Payments above 1,000,000 INR need a second checker.")
            .metadata(Map.of(IngestionService.META_SOURCE, "payments-policy.md", IngestionService.META_CHUNK_INDEX, 2))
            .score(0.8)
            .build();
        when(retriever.retrieve(anyString())).thenReturn(List.of(first, second));
        when(chatClient.prompt().system(anyString()).user(anyString()).call().content())
            .thenReturn("No, the maker and checker must differ [1].");

        AnswerResponse response = service.ask("Can one person create and approve a payment?");

        assertThat(response.grounded()).isTrue();
        assertThat(response.answer()).contains("[1]");
        assertThat(response.citations()).hasSize(2);
        assertThat(response.citations().get(0).number()).isEqualTo(1);
        assertThat(response.citations().get(0).source()).isEqualTo("payments-policy.md");
        assertThat(response.citations().get(0).score()).isEqualTo(0.912);
        assertThat(response.citations().get(1).chunkIndex()).isEqualTo(2);
    }

    @Test
    void userMessageNumbersEachPassageWithItsSource() {
        Document doc = new Document("Late messages arrive within 4 minutes.",
            Map.of(IngestionService.META_SOURCE, "oncall-runbook.md"));

        String message = AskService.buildUserMessage("How late can messages be?", List.of(doc));

        assertThat(message).contains("[1] (oncall-runbook.md)").endsWith("Question: How late can messages be?");
    }
}
