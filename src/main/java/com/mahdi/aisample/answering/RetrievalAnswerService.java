package com.mahdi.aisample.answering;

import com.mahdi.aisample.retrieval.RetrievalResult;
import com.mahdi.aisample.retrieval.Retriever;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Profile("!openai")
public class RetrievalAnswerService implements AnswerService {
    private static final int SOURCE_LIMIT = 3;

    private final Retriever retriever;
    private final ConversationMemoryService memory;
    private final DeterministicAnswerComposer answerComposer;

    public RetrievalAnswerService(Retriever retriever, ConversationMemoryService memory, DeterministicAnswerComposer answerComposer) {
        this.retriever = retriever;
        this.memory = memory;
        this.answerComposer = answerComposer;
    }

    @Override
    public AnswerResponse answer(String question, String requestedSessionId) {
        String sessionId = memory.resolveSessionId(requestedSessionId);
        List<ConversationMemoryService.Turn> recentTurns = memory.recentTurns(sessionId);
        List<RetrievalResult> results = retriever.retrieve(retrievalQuery(question, recentTurns), SOURCE_LIMIT);
        if (results.isEmpty()) {
            AnswerResponse fallback = answerComposer.notFound(question, sessionId);
            memory.remember(sessionId, question, fallback.answer());
            return fallback;
        }

        List<RetrievalResult> selectedResults = answerComposer.selectRelevantResults(results);
        String answer = answerComposer.composeExtractiveAnswer(selectedResults);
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

    private String retrievalQuery(String question, List<ConversationMemoryService.Turn> recentTurns) {
        if (recentTurns.isEmpty()) {
            return question;
        }
        ConversationMemoryService.Turn lastTurn = recentTurns.getLast();
        return question + "\nPrevious question: " + lastTurn.question() + "\nPrevious answer: " + lastTurn.answer();
    }
}
