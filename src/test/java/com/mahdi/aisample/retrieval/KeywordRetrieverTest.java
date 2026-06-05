package com.mahdi.aisample.retrieval;

import com.mahdi.aisample.docs.KnowledgeBase;
import com.mahdi.aisample.docs.KnowledgeDocument;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordRetrieverTest {
    private final KnowledgeBase knowledgeBase = () -> List.of(
            new KnowledgeDocument("leave.md", "Leave", "Employees receive 20 paid vacation days."),
            new KnowledgeDocument("support.md", "Support", "Critical incidents are escalated within 15 minutes.")
    );

    @Test
    void ranksMatchingDocumentsFirst() {
        var retriever = new KeywordRetriever(knowledgeBase);

        List<RetrievalResult> results = retriever.retrieve("How many vacation days do employees get?", 2);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().document().id()).isEqualTo("leave.md");
        assertThat(results.getFirst().excerpt()).contains("20 paid vacation days");
    }

    @Test
    void returnsNoResultsWhenThereIsNoOverlap() {
        var retriever = new KeywordRetriever(knowledgeBase);

        List<RetrievalResult> results = retriever.retrieve("office parking rules", 2);

        assertThat(results).isEmpty();
    }
}
