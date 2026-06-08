package com.mahdi.aisample.docs;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DocumentChunker {
    private static final int MAX_CHUNK_CHARS = 420;

    public List<String> chunk(String content) {
        List<String> chunks = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String rawLine : content.strip().split("\\R")) {
            String line = rawLine.replaceAll("\\s+", " ").trim();
            if (line.isBlank()) {
                flush(chunks, current);
                continue;
            }
            if (isHeading(line) && !current.isEmpty()) {
                flush(chunks, current);
            }
            if (!current.isEmpty() && current.length() + line.length() + 1 > MAX_CHUNK_CHARS) {
                flush(chunks, current);
            }
            if (!current.isEmpty()) {
                current.append("\n");
            }
            current.append(line);
        }

        flush(chunks, current);
        return chunks.isEmpty() ? List.of(content.strip()) : List.copyOf(chunks);
    }

    private boolean isHeading(String line) {
        return line.matches("^#{1,6}\\s+.+") || line.length() <= 80 && !line.endsWith(".") && !line.contains(":");
    }

    private void flush(List<String> chunks, StringBuilder current) {
        if (!current.isEmpty()) {
            chunks.add(current.toString());
            current.setLength(0);
        }
    }
}
