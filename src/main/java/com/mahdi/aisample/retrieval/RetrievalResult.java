package com.mahdi.aisample.retrieval;

import com.mahdi.aisample.docs.KnowledgeDocument;

public record RetrievalResult(KnowledgeDocument document, double score, String excerpt) {
}
