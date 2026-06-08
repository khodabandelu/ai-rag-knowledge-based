package com.mahdi.aisample.answering;

import com.mahdi.aisample.docs.KnowledgeDocument;
import com.mahdi.aisample.retrieval.RetrievalResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DeterministicAnswerComposerTest {
    private final DeterministicAnswerComposer composer = new DeterministicAnswerComposer();

    @Test
    void returnsStableNotFoundResponseWithoutSources() {
        AnswerResponse response = composer.notFound("Unknown?", "session-1");

        assertThat(response.answer()).contains("could not find");
        assertThat(response.confidence()).isZero();
        assertThat(response.sources()).isEmpty();
        assertThat(response.sessionId()).isEqualTo("session-1");
    }

    @Test
    void composesExtractiveAnswerOnlyFromRetrievedSources() {
        var result = new RetrievalResult(
                new KnowledgeDocument("support.md#chunk-1", "support.md", "Support", "Critical incidents escalate in 15 minutes.", 1),
                0.9,
                "Critical incidents escalate in 15 minutes."
        );

        String answer = composer.composeExtractiveAnswer(List.of(result));

        assertThat(answer).isEqualTo("Based on the company documents: Critical incidents escalate in 15 minutes.");
    }

    @Test
    void filtersWeakSecondarySources() {
        var strong = new RetrievalResult(new KnowledgeDocument("a", "A", "strong match"), 1.0, "strong match");
        var weak = new RetrievalResult(new KnowledgeDocument("b", "B", "weak match"), 0.2, "weak match");

        assertThat(composer.selectRelevantResults(List.of(strong, weak)))
                .containsExactly(strong);
    }
}
