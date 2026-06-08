package com.mahdi.aisample.docs.title;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Locale;

@Component
@Profile("!openai")
public class DeterministicDocumentTitleResolver implements DocumentTitleResolver {
    @Override
    public String resolveTitle(Path path, String extractedText) {
        return extractedText.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .map(line -> line.replaceFirst("^#{1,6}\\s*", ""))
                .filter(line -> line.length() <= 120)
                .findFirst()
                .orElseGet(() -> titleFromFilename(path));
    }

    private String titleFromFilename(Path path) {
        String filename = path.getFileName().toString();
        int extensionStart = filename.lastIndexOf('.');
        String name = extensionStart > 0 ? filename.substring(0, extensionStart) : filename;
        String[] parts = name.replace('_', '-').split("-");
        StringBuilder title = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (!title.isEmpty()) {
                title.append(' ');
            }
            title.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            title.append(part.substring(1));
        }
        return title.isEmpty() ? filename : title.toString();
    }
}
