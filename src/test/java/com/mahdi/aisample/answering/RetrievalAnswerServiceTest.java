package com.mahdi.aisample.answering;

import com.mahdi.aisample.docs.KnowledgeDocument;
import com.mahdi.aisample.retrieval.RetrievalResult;
import com.mahdi.aisample.retrieval.Retriever;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RetrievalAnswerServiceTest {
    @Test
    void answersWithSourcesWhenRetrieverFindsMatches() {
        Retriever retriever = (question, limit) -> List.of(new RetrievalResult(
                new KnowledgeDocument("faq.md", "FAQ", "NovaPay supports USD and EUR."),
                1.5,
                "NovaPay supports USD and EUR."
        ));
        var service = new RetrievalAnswerService(retriever, memory(), new DeterministicAnswerComposer());

        AnswerResponse response = service.answer("Which currencies are supported?", null);

        assertThat(response.answer()).contains("NovaPay supports USD and EUR");
        assertThat(response.confidence()).isGreaterThan(0);
        assertThat(response.sources()).extracting(AnswerResponse.Source::id).containsExactly("faq.md");
    }

    @Test
    void returnsFallbackWhenRetrieverFindsNothing() {
        var service = new RetrievalAnswerService((question, limit) -> List.of(), memory(), new DeterministicAnswerComposer());

        AnswerResponse response = service.answer("What is the office WiFi password?", null);

        assertThat(response.confidence()).isZero();
        assertThat(response.sources()).isEmpty();
        assertThat(response.answer()).contains("could not find");
    }

    @Test
    void filtersWeakSecondarySourcesOutOfTheFinalAnswer() {
        Retriever retriever = (question, limit) -> List.of(
                new RetrievalResult(
                        new KnowledgeDocument("leave.md", "Leave", "Employees receive 20 paid vacation days."),
                        1.0,
                        "Employees receive 20 paid vacation days."
                ),
                new RetrievalResult(
                        new KnowledgeDocument("faq.md", "FAQ", "Onboarding takes two business days."),
                        0.2,
                        "Onboarding takes two business days."
                )
        );
        var service = new RetrievalAnswerService(retriever, memory(), new DeterministicAnswerComposer());

        AnswerResponse response = service.answer("How many vacation days do employees get?", null);

        assertThat(response.answer()).contains("20 paid vacation days");
        assertThat(response.answer()).doesNotContain("Onboarding");
        assertThat(response.sources()).extracting(AnswerResponse.Source::id).containsExactly("leave.md");
    }

    @Test
    void preservesProvidedSessionId() {
        Retriever retriever = (question, limit) -> List.of(new RetrievalResult(
                new KnowledgeDocument("support.md", "Support", "Critical incidents are escalated within 15 minutes."),
                1.0,
                "Critical incidents are escalated within 15 minutes."
        ));
        var service = new RetrievalAnswerService(retriever, memory(), new DeterministicAnswerComposer());

        AnswerResponse response = service.answer("When do we escalate?", "demo-session");

        assertThat(response.sessionId()).isEqualTo("demo-session");
    }

    private ConversationMemoryService memory() {
        return new ConversationMemoryService(MessageWindowChatMemory.builder().maxMessages(12).build());
    }
}
