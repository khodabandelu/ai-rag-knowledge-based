package com.mahdi.aisample.docs.title;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
@Profile("openai")
public class OpenAiDocumentTitleResolver implements DocumentTitleResolver {
    private static final int SAMPLE_LENGTH = 1_200;

    private final ChatClient chatClient;
    private final DeterministicDocumentTitleResolver fallback = new DeterministicDocumentTitleResolver();

    public OpenAiDocumentTitleResolver(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem(String.join(" ",
                        "You name internal knowledge-base documents.",
                        "Return only a short human-readable title.",
                        "Do not add quotes, markdown, explanations, or punctuation at the end."))
                .build();
    }

    @Override
    public String resolveTitle(Path path, String extractedText) {
        try {
            String prompt = String.join("\n",
                    "Infer the best document title from this file name and extracted text sample.",
                    "File name: " + path.getFileName(),
                    "Text sample:",
                    sample(extractedText));
            String title = chatClient.prompt().user(prompt).call().content();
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
