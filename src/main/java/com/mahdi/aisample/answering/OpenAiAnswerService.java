package com.mahdi.aisample.answering;

import com.mahdi.aisample.prompt.PromptTemplateRenderer;
import com.mahdi.aisample.retrieval.RetrievalResult;
import com.mahdi.aisample.retrieval.Retriever;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Profile("openai")
public class OpenAiAnswerService implements AnswerService {
    private static final int SOURCE_LIMIT = 3;
    private static final double MIN_RELIABLE_VECTOR_SCORE = 0.35;

    private final Retriever retriever;
    private final ConversationMemoryService memory;
    private final ChatClient chatClient;
    private final PromptTemplateRenderer promptTemplateRenderer;
    private final DeterministicAnswerComposer answerComposer;

    public OpenAiAnswerService(
            Retriever retriever,
            ConversationMemoryService memory,
            ChatClient.Builder chatClientBuilder,
            PromptTemplateRenderer promptTemplateRenderer,
            DeterministicAnswerComposer answerComposer
    ) {
        this.retriever = retriever;
        this.memory = memory;
        this.promptTemplateRenderer = promptTemplateRenderer;
        this.answerComposer = answerComposer;
        this.chatClient = chatClientBuilder
                .defaultSystem(promptTemplateRenderer.render("answer-system.st", Map.of()))
                .build();
    }

    @Override
    public AnswerResponse answer(String question, String requestedSessionId) {
        String sessionId = memory.resolveSessionId(requestedSessionId);
        List<ConversationMemoryService.Turn> recentTurns = memory.recentTurns(sessionId);
        List<RetrievalResult> results = retriever.retrieve(retrievalQuery(question, recentTurns), SOURCE_LIMIT);
        if (!hasReliableRetrieval(results)) {
            AnswerResponse fallback = answerComposer.notFound(question, sessionId);
            memory.remember(sessionId, question, fallback.answer());
            return fallback;
        }

        List<RetrievalResult> selectedResults = answerComposer.selectRelevantResults(results);
        String answer = modelAnswerOrDeterministicFallback(question, sessionId, selectedResults);
        AnswerResponse response = new AnswerResponse(
                question,
                answer,
                answerComposer.confidence(selectedResults.getFirst().score()),
                answerComposer.toSources(selectedResults),
                sessionId
        );
        memory.remember(sessionId, question, answer);
        return response;
    }

    private boolean hasReliableRetrieval(List<RetrievalResult> results) {
        return !results.isEmpty() && results.getFirst().score() >= MIN_RELIABLE_VECTOR_SCORE;
    }

    private String modelAnswerOrDeterministicFallback(
            String question,
            String sessionId,
            List<RetrievalResult> selectedResults
    ) {
        try {
            String answer = chatClient.prompt()
                    .user(userPrompt(question, sessionId, selectedResults))
                    .call()
                    .content();
            if (answer == null || answer.isBlank()) {
                return answerComposer.composeExtractiveAnswer(selectedResults);
            }
            return answer;
        } catch (RuntimeException exception) {
            return answerComposer.composeExtractiveAnswer(selectedResults);
        }
    }

    private String userPrompt(String question, String sessionId, List<RetrievalResult> selectedResults) {
        return promptTemplateRenderer.render("answer-user.st", Map.of(
                "question", question,
                "conversation", conversationContext(sessionId),
                "context", retrievedContext(selectedResults)
        ));
    }

    private String conversationContext(String sessionId) {
        List<ConversationMemoryService.Turn> turns = memory.recentTurns(sessionId);
        if (turns.isEmpty()) {
            return "No prior turns.";
        }
        StringBuilder context = new StringBuilder();
        for (ConversationMemoryService.Turn turn : turns) {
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

    private String retrievalQuery(String question, List<ConversationMemoryService.Turn> recentTurns) {
        if (recentTurns.isEmpty()) {
            return question;
        }
        ConversationMemoryService.Turn lastTurn = recentTurns.getLast();
        return question + "\nPrevious question: " + lastTurn.question() + "\nPrevious answer: " + lastTurn.answer();
    }
}
