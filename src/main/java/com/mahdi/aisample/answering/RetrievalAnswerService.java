package com.mahdi.aisample.answering;

import com.mahdi.aisample.retrieval.RetrievalResult;
import com.mahdi.aisample.retrieval.Retriever;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.List;

@Service
@Profile("!openai")
public class RetrievalAnswerService implements AnswerService {
    private static final int SOURCE_LIMIT = 3;
    private static final DecimalFormat CONFIDENCE_FORMAT = new DecimalFormat("0.00");

    private final Retriever retriever;

    public RetrievalAnswerService(Retriever retriever) {
        this.retriever = retriever;
    }

    @Override
    public AnswerResponse answer(String question) {
        List<RetrievalResult> results = retriever.retrieve(question, SOURCE_LIMIT);
        if (results.isEmpty()) {
            return new AnswerResponse(
                    question,
                    "I could not find this in the company knowledge base. Please ask about NovaPay policy, product, onboarding, payments, refunds, webhooks, or support escalation.",
                    0.0,
                    List.of()
            );
        }

        List<RetrievalResult> selectedResults = selectRelevantResults(results);
        String answer = composeAnswer(selectedResults);
        double confidence = confidence(selectedResults.getFirst().score());
        List<AnswerResponse.Source> sources = selectedResults.stream()
                .map(result -> new AnswerResponse.Source(
                        result.document().id(),
                        result.document().title(),
                        round(result.score()),
                        result.excerpt()
                ))
                .toList();
        return new AnswerResponse(question, answer, confidence, sources);
    }

    private List<RetrievalResult> selectRelevantResults(List<RetrievalResult> results) {
        double minimumScore = results.getFirst().score() * 0.6;
        return results.stream()
                .filter(result -> result.score() >= minimumScore)
                .toList();
    }

    private String composeAnswer(List<RetrievalResult> results) {
        StringBuilder answer = new StringBuilder("Based on the company documents: ");
        for (int index = 0; index < results.size(); index++) {
            if (index > 0) {
                answer.append(" ");
            }
            answer.append(cleanExcerpt(results.get(index).excerpt()));
        }
        return answer.toString();
    }

    private String cleanExcerpt(String excerpt) {
        return excerpt.replaceAll("(?m)^#{1,6}\\s*", "").replaceAll("\\s+", " ").trim();
    }

    private double confidence(double topScore) {
        return round(Math.min(0.95, topScore / 2.5));
    }

    private double round(double value) {
        return Double.parseDouble(CONFIDENCE_FORMAT.format(value));
    }
}
