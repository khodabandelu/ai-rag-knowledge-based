package com.mahdi.aisample.retrieval;

import com.mahdi.aisample.docs.KnowledgeDocument;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("openai")
public class VectorStoreRetriever implements Retriever {
    private final VectorStore vectorStore;

    public VectorStoreRetriever(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public List<RetrievalResult> retrieve(String question, int limit) {
        SearchRequest request = SearchRequest.builder()
                .query(question)
                .topK(limit)
                .similarityThreshold(0.25)
                .build();

        return vectorStore.similaritySearch(request).stream()
                .filter(Document::isText)
                .map(this::toRetrievalResult)
                .toList();
    }

    private RetrievalResult toRetrievalResult(Document document) {
        String sourceId = metadata(document, "sourceId", document.getId());
        String title = metadata(document, "title", sourceId);
        int chunkIndex = chunkIndex(document);
        String text = document.getText() == null ? "" : document.getText();
        KnowledgeDocument knowledgeDocument = new KnowledgeDocument(document.getId(), sourceId, title, text, chunkIndex);
        return new RetrievalResult(knowledgeDocument, document.getScore() == null ? 0.0 : document.getScore(), text);
    }

    private String metadata(Document document, String key, String fallback) {
        Object value = document.getMetadata().get(key);
        return value == null ? fallback : value.toString();
    }

    private int chunkIndex(Document document) {
        Object value = document.getMetadata().get("chunkIndex");
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return value == null ? 0 : Integer.parseInt(value.toString());
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
