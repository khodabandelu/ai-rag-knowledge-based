package com.mahdi.aisample.retrieval;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class VectorStoreRetrieverTest {
    @Test
    void mapsVectorDocumentsBackToKnowledgeSources() {
        VectorStore vectorStore = new StubVectorStore(List.of(new Document(
                "faq.md#chunk-1",
                "NovaPay supports USD and EUR.",
                Map.of("sourceId", "faq.md", "title", "NovaPay FAQ", "chunkIndex", 1)
        )));
        var retriever = new VectorStoreRetriever(vectorStore);

        List<RetrievalResult> results = retriever.retrieve("currencies", 3);

        assertThat(results).hasSize(1);
        assertThat(results.getFirst().document().id()).isEqualTo("faq.md#chunk-1");
        assertThat(results.getFirst().document().sourceId()).isEqualTo("faq.md");
        assertThat(results.getFirst().document().title()).isEqualTo("NovaPay FAQ");
        assertThat(results.getFirst().document().chunkIndex()).isEqualTo(1);
        assertThat(results.getFirst().excerpt()).contains("USD and EUR");
    }

    private record StubVectorStore(List<Document> documents) implements VectorStore {
        @Override
        public void add(List<Document> documents) {
        }

        @Override
        public void delete(List<String> idList) {
        }

        @Override
        public void delete(Filter.Expression filterExpression) {
        }

        @Override
        public List<Document> similaritySearch(SearchRequest request) {
            return documents;
        }

        @Override
        public <T> Optional<T> getNativeClient() {
            return Optional.empty();
        }
    }
}
