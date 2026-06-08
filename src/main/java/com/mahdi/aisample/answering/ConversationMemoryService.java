package com.mahdi.aisample.answering;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class ConversationMemoryService {
    private final ChatMemory chatMemory;

    public ConversationMemoryService(ChatMemory chatMemory) {
        this.chatMemory = chatMemory;
    }

    public String resolveSessionId(String requestedSessionId) {
        if (requestedSessionId == null || requestedSessionId.isBlank()) {
            return UUID.randomUUID().toString();
        }
        return requestedSessionId.trim();
    }

    public List<Turn> recentTurns(String sessionId) {
        List<Message> messages = chatMemory.get(sessionId);
        java.util.ArrayList<Turn> turns = new java.util.ArrayList<>();
        String pendingQuestion = null;
        for (Message message : messages) {
            if (message instanceof UserMessage) {
                pendingQuestion = safeText(message);
            } else if (message instanceof AssistantMessage && pendingQuestion != null) {
                turns.add(new Turn(pendingQuestion, safeText(message)));
                pendingQuestion = null;
            }
        }
        return List.copyOf(turns);
    }

    public void remember(String sessionId, String question, String answer) {
        chatMemory.add(sessionId, List.of(new UserMessage(question), new AssistantMessage(answer)));
    }

    private String safeText(Message message) {
        return message.getText() == null ? "" : message.getText();
    }

    public record Turn(String question, String answer) {
    }
}
