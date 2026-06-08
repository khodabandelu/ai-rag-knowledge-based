package com.mahdi.aisample.answering;

import com.mahdi.aisample.retrieval.RetrievalResult;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.util.List;

@Component
public class DeterministicAnswerComposer {
    public static final String NOT_FOUND_ANSWER = "I could not find this in the company knowledge base. Please ask about NovaPay policy, product, onboarding, payments, refunds, webhooks, support escalation, or merchant onboarding.";

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.00");

    public AnswerResponse notFound(String question, String sessionId) {
        return new AnswerResponse(question, NOT_FOUND_ANSWER, 0.0, List.of(), sessionId);
    }

    public List<RetrievalResult> selectRelevantResults(List<RetrievalResult> results) {
        if (results.isEmpty()) {
            return List.of();
        }
        double minimumScore = results.getFirst().score() * 0.6;
        return results.stream()
                .filter(result -> result.score() >= minimumScore)
                .toList();
    }

    public String composeExtractiveAnswer(List<RetrievalResult> results) {
        StringBuilder answer = new StringBuilder("Based on the company documents: ");
        for (int index = 0; index < results.size(); index++) {
            if (index > 0) {
                answer.append(" ");
            }
            answer.append(cleanExcerpt(results.get(index).excerpt()));
        }
        return answer.toString();
    }

    public List<AnswerResponse.Source> toSources(List<RetrievalResult> results) {
        return results.stream()
                .map(result -> new AnswerResponse.Source(
                        result.document().sourceId(),
                        result.document().title(),
                        round(result.score()),
                        result.excerpt()
                ))
                .toList();
    }

    public double confidence(double topScore) {
        return round(Math.min(0.95, topScore / 2.5));
    }

    private String cleanExcerpt(String excerpt) {
        return excerpt.replaceAll("(?m)^#{1,6}\\s*", "").replaceAll("\\s+", " ").trim();
    }

    private double round(double value) {
        return Double.parseDouble(DECIMAL_FORMAT.format(value));
    }
}
