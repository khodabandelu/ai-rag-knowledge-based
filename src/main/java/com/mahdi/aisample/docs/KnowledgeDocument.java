package com.mahdi.aisample.docs;

public record KnowledgeDocument(
        String id,
        String sourceId,
        String title,
        String content,
        int chunkIndex
) {
    public KnowledgeDocument(String id, String title, String content) {
        this(id, id, title, content, 0);
    }
}
