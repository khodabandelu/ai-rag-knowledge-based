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
    private static final String SYSTEM_PROMPT = String.join(" ",
            "You are NovaPay's internal company knowledge bot.",
            "Answer only from the provided company context.",
            "Use conversation memory only to understand follow-up references, not as a source of policy facts.",
            "If the context does not contain the answer, say that the information is not in the knowledge base.",
            "Keep answers concise and do not invent policy, product, or support details.");

    private final Retriever retriever;
    private final ConversationMemory memory;
    private final ChatClient chatClient;

    public OpenAiAnswerService(Retriever retriever, ConversationMemory memory, ChatClient.Builder chatClientBuilder) {
        this.retriever = retriever;
        this.memory = memory;
        this.chatClient = chatClientBuilder.defaultSystem(SYSTEM_PROMPT).build();
    }

    @Override
    public AnswerResponse answer(String question, String requestedSessionId) {
        String sessionId = memory.resolveSessionId(requestedSessionId);
        List<ConversationMemory.Turn> recentTurns = memory.recentTurns(sessionId);
        List<RetrievalResult> results = retriever.retrieve(retrievalQuery(question, recentTurns), SOURCE_LIMIT);
        if (results.isEmpty()) {
            String fallback = "I could not find this in the company knowledge base. Please ask about NovaPay policy, product, onboarding, payments, refunds, webhooks, or support escalation.";
            memory.remember(sessionId, question, fallback);
            return new AnswerResponse(question, fallback, 0.0, List.of(), sessionId);
        }

        List<RetrievalResult> selectedResults = selectRelevantResults(results);
        String answer = chatClient.prompt()
                .user(userPrompt(question, sessionId, selectedResults))
                .call()
                .content();

        memory.remember(sessionId, question, answer);
        return new AnswerResponse(
                question,
                answer,
                confidence(selectedResults.getFirst().score()),
                toSources(selectedResults),
                sessionId
        );
    }

    private String userPrompt(String question, String sessionId, List<RetrievalResult> selectedResults) {
        return String.join("\n",
                "Question:",
                question,
                "",
                "Recent conversation:",
                conversationContext(sessionId),
                "",
                "Retrieved company context:",
                retrievedContext(selectedResults),
                "",
                "Write the best answer using only the retrieved company context.",
                "Do not cite source names in the answer body because sources are returned separately by the API.");
    }

    private List<RetrievalResult> selectRelevantResults(List<RetrievalResult> results) {
        double minimumScore = results.getFirst().score() * 0.6;
        return results.stream()
                .filter(result -> result.score() >= minimumScore)
                .toList();
    }

    private String conversationContext(String sessionId) {
        List<ConversationMemory.Turn> turns = memory.recentTurns(sessionId);
        if (turns.isEmpty()) {
            return "No prior turns.";
        }
        StringBuilder context = new StringBuilder();
        for (ConversationMemory.Turn turn : turns) {
            context.append("User: ").append(turn.question()).append("\n")
                    .append("Assistant: ").append(turn.answer()).append("\n");
        }
        return context.toString();
    }

    private String retrievedContext(List<RetrievalResult> results) {
        StringBuilder context = new StringBuilder();
        for (RetrievalResult result : results) {
            context.append("Source: ")
                    .append(result.document().sourceId())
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
                        result.document().sourceId(),
                        result.document().title(),
                        round(result.score()),
                        result.excerpt()
                ))
                .toList();
    }

    private String retrievalQuery(String question, List<ConversationMemory.Turn> recentTurns) {
        if (recentTurns.isEmpty()) {
            return question;
        }
        ConversationMemory.Turn lastTurn = recentTurns.getLast();
        return question + "\nPrevious question: " + lastTurn.question() + "\nPrevious answer: " + lastTurn.answer();
    }

    private double confidence(double topScore) {
        return round(Math.min(0.95, topScore / 2.5));
    }

    private double round(double value) {
        return Double.parseDouble(DECIMAL_FORMAT.format(value));
    }
}
