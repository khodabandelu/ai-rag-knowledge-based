package com.mahdi.aisample.answering;

import com.mahdi.aisample.docs.KnowledgeDocument;
import com.mahdi.aisample.retrieval.RetrievalResult;
import com.mahdi.aisample.retrieval.Retriever;
import org.junit.jupiter.api.Test;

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
        var service = new RetrievalAnswerService(retriever);

        AnswerResponse response = service.answer("Which currencies are supported?");

        assertThat(response.answer()).contains("NovaPay supports USD and EUR");
        assertThat(response.confidence()).isGreaterThan(0);
        assertThat(response.sources()).extracting(AnswerResponse.Source::id).containsExactly("faq.md");
    }

    @Test
    void returnsFallbackWhenRetrieverFindsNothing() {
        var service = new RetrievalAnswerService((question, limit) -> List.of());

        AnswerResponse response = service.answer("What is the office WiFi password?");

        assertThat(response.confidence()).isZero();
        assertThat(response.sources()).isEmpty();
        assertThat(response.answer()).contains("could not find");
    }
}
