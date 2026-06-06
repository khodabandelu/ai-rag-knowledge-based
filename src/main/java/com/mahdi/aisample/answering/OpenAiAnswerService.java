package com.mahdi.aisample.answering;

import com.mahdi.aisample.retrieval.RetrievalResult;
import com.mahdi.aisample.retrieval.Retriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.List;

@Service
@Profile("openai")
public class OpenAiAnswerService implements AnswerService {
    private static final int SOURCE_LIMIT = 3;
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("0.00");

    private final Retriever retriever;
    private final ChatClient chatClient;

    public OpenAiAnswerService(Retriever retriever, ChatClient.Builder chatClientBuilder) {
        this.retriever = retriever;
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        You are NovaPay's internal company knowledge bot.
                        Answer only from the provided company context.
                        If the context does not contain the answer, say that the information is not in the knowledge base.
                        Keep answers concise and do not invent policy, product, or support details.
                        """)
                .build();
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

        String prompt = """
                Question:
                %s

                Company context:
                %s

                Write the best answer using only this context.
                """.formatted(question, context(results));

        String answer = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return new AnswerResponse(
                question,
                answer,
                confidence(results.getFirst().score()),
                toSources(results)
        );
    }

    private String context(List<RetrievalResult> results) {
        StringBuilder context = new StringBuilder();
        for (RetrievalResult result : results) {
            context.append("Source: ")
                    .append(result.document().id())
                    .append(" - ")
                    .append(result.document().title())
                    .append("\n")
                    .append(result.excerpt())
                    .append("\n\n");
        }
        return context.toString();
    }

    private List<AnswerResponse.Source> toSources(List<RetrievalResult> results) {
        return results.stream()
                .map(result -> new AnswerResponse.Source(
                        result.document().id(),
                        result.document().title(),
                        round(result.score()),
                        result.excerpt()
                ))
                .toList();
    }

    private double confidence(double topScore) {
        return round(Math.min(0.95, topScore / 2.5));
    }

    private double round(double value) {
        return Double.parseDouble(DECIMAL_FORMAT.format(value));
    }
}
