package com.mahdi.aisample.retrieval;

import java.util.List;

public interface Retriever {
    List<RetrievalResult> retrieve(String question, int limit);
}
