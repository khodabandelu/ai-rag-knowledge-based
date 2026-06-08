package com.mahdi.aisample.answering;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class ConversationMemory {
    private static final int MAX_TURNS_PER_SESSION = 6;

    private final ConcurrentMap<String, List<Turn>> sessions = new ConcurrentHashMap<>();

    public String resolveSessionId(String requestedSessionId) {
        if (requestedSessionId == null || requestedSessionId.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return requestedSessionId.trim();
    }

    public List<Turn> recentTurns(String sessionId) {
        return List.copyOf(sessions.getOrDefault(sessionId, List.of()));
    }

    public void remember(String sessionId, String question, String answer) {
        sessions.compute(sessionId, (key, existingTurns) -> {
            List<Turn> turns = existingTurns == null ? new ArrayList<>() : new ArrayList<>(existingTurns);
            turns.add(new Turn(question, answer));
            if (turns.size() > MAX_TURNS_PER_SESSION) {
                turns = turns.subList(turns.size() - MAX_TURNS_PER_SESSION, turns.size());
            }
            return turns;
        });
    }

    public record Turn(String question, String answer) {
    }
}
