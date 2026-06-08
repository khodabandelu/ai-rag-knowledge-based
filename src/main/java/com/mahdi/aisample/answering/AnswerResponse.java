package com.mahdi.aisample.answering;

import java.util.List;

public record AnswerResponse(String question, String answer, double confidence, List<Source> sources, String sessionId) {
    public record Source(String id, String title, double score, String excerpt) {
    }
}
