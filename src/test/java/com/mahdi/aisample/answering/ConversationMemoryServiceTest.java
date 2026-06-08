package com.mahdi.aisample.answering;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;

import static org.assertj.core.api.Assertions.assertThat;

class ConversationMemoryServiceTest {
    @Test
    void storesTurnsUsingSpringAiChatMemory() {
        var memory = new ConversationMemoryService(MessageWindowChatMemory.builder().maxMessages(12).build());

        memory.remember("session-1", "What currencies?", "USD and EUR.");

        assertThat(memory.recentTurns("session-1"))
                .extracting(ConversationMemoryService.Turn::question)
                .containsExactly("What currencies?");
        assertThat(memory.recentTurns("session-1"))
                .extracting(ConversationMemoryService.Turn::answer)
                .containsExactly("USD and EUR.");
    }

    @Test
    void generatesSessionIdWhenMissing() {
        var memory = new ConversationMemoryService(MessageWindowChatMemory.builder().maxMessages(12).build());

        assertThat(memory.resolveSessionId(null)).isNotBlank();
        assertThat(memory.resolveSessionId("  existing-session  ")).isEqualTo("existing-session");
    }
}
