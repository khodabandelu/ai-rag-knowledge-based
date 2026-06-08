package com.mahdi.aisample.docs.title;

import com.mahdi.aisample.prompt.PromptTemplateRenderer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Map;

@Component
@Profile("openai")
public class OpenAiDocumentTitleResolver implements DocumentTitleResolver {
    private static final int SAMPLE_LENGTH = 1_200;

    private final ChatClient chatClient;
    private final PromptTemplateRenderer promptTemplateRenderer;
    private final DeterministicDocumentTitleResolver fallback = new DeterministicDocumentTitleResolver();

    public OpenAiDocumentTitleResolver(ChatClient.Builder chatClientBuilder, PromptTemplateRenderer promptTemplateRenderer) {
        this.promptTemplateRenderer = promptTemplateRenderer;
        this.chatClient = chatClientBuilder
                .defaultSystem(promptTemplateRenderer.render("title-system.st", Map.of()))
                .build();
    }

    @Override
    public String resolveTitle(Path path, String extractedText) {
        try {
            String title = chatClient.prompt()
                    .user(promptTemplateRenderer.render("title-user.st", Map.of(
                            "fileName", path.getFileName().toString(),
                            "textSample", sample(extractedText)
                    )))
                    .call()
                    .content();
            if (title == null || title.isBlank()) {
                return fallback.resolveTitle(path, extractedText);
            }
            return title.replaceAll("^[\\\"']|[\\\"']$", "").trim();
        } catch (RuntimeException exception) {
            return fallback.resolveTitle(path, extractedText);
        }
    }

    private String sample(String text) {
        if (text.length() <= SAMPLE_LENGTH) {
            return text;
        }
        return text.substring(0, SAMPLE_LENGTH);
    }
}
