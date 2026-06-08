package com.mahdi.aisample.retrieval;

import com.mahdi.aisample.docs.KnowledgeBase;
import com.mahdi.aisample.docs.KnowledgeDocument;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Profile("openai")
public class VectorIndexService implements ApplicationRunner {
    private final KnowledgeBase knowledgeBase;
    private final VectorStore vectorStore;

    public VectorIndexService(KnowledgeBase knowledgeBase, VectorStore vectorStore) {
        this.knowledgeBase = knowledgeBase;
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(ApplicationArguments args) {
        vectorStore.add(knowledgeBase.documents().stream()
                .map(this::toVectorDocument)
                .toList());
    }

    private Document toVectorDocument(KnowledgeDocument document) {
        return new Document(document.id(), document.content(), Map.of(
                "sourceId", document.sourceId(),
                "title", document.title(),
                "chunkIndex", document.chunkIndex()
        ));
    }
}
