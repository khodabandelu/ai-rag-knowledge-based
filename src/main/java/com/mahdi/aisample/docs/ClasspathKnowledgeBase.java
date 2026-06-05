package com.mahdi.aisample.docs;

import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

@Component
public class ClasspathKnowledgeBase implements KnowledgeBase {
    private final List<KnowledgeDocument> documents;

    public ClasspathKnowledgeBase() {
        this.documents = loadDocuments();
    }

    @Override
    public List<KnowledgeDocument> documents() {
        return documents;
    }

    private List<KnowledgeDocument> loadDocuments() {
        Path docsDirectory = Path.of("docs");
        if (Files.isDirectory(docsDirectory)) {
            try (var files = Files.list(docsDirectory)) {
                List<KnowledgeDocument> fileSystemDocuments = files
                        .filter(path -> path.getFileName().toString().endsWith(".md"))
                        .sorted()
                        .map(this::toDocument)
                        .toList();
                if (!fileSystemDocuments.isEmpty()) {
                    return fileSystemDocuments;
                }
            } catch (IOException exception) {
                throw new IllegalStateException("Unable to load knowledge documents from docs/", exception);
            }
        }

        try {
            var resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:/docs/*.md");
            return java.util.Arrays.stream(resources)
                    .sorted(Comparator.comparing(Resource::getFilename, Comparator.nullsLast(String::compareTo)))
                    .map(this::toDocument)
                    .toList();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load knowledge documents", exception);
        }
    }

    private KnowledgeDocument toDocument(Path path) {
        try {
            String filename = path.getFileName().toString();
            String content = Files.readString(path, StandardCharsets.UTF_8);
            return new KnowledgeDocument(filename, extractTitle(filename, content), content);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read knowledge document " + path, exception);
        }
    }

    private KnowledgeDocument toDocument(Resource resource) {
        try {
            String filename = resource.getFilename();
            String content = resource.getContentAsString(StandardCharsets.UTF_8);
            return new KnowledgeDocument(filename, extractTitle(filename, content), content);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read knowledge document " + resource.getFilename(), exception);
        }
    }

    private String extractTitle(String fallback, String content) {
        return content.lines()
                .filter(line -> line.startsWith("# "))
                .map(line -> line.substring(2).trim())
                .findFirst()
                .orElse(fallback);
    }
}
