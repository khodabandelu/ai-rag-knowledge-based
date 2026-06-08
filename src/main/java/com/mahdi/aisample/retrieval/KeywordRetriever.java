package com.mahdi.aisample.retrieval;

import com.mahdi.aisample.docs.KnowledgeBase;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

@Component
@Profile("!openai")
public class KeywordRetriever implements Retriever {
    private static final Pattern TOKEN_SPLITTER = Pattern.compile("[^a-z0-9_]+", Pattern.CASE_INSENSITIVE);
    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "and", "are", "as", "at", "be", "by", "can", "do", "does", "for", "from",
            "how", "i", "in", "is", "it", "of", "on", "or", "should", "the", "to", "what", "when",
            "where", "which", "who", "why", "with"
    );

    private final KnowledgeBase knowledgeBase;

    public KeywordRetriever(KnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    @Override
    public List<RetrievalResult> retrieve(String question, int limit) {
        Set<String> queryTokens = tokenize(question);
        if (queryTokens.isEmpty()) {
            return List.of();
        }

        return knowledgeBase.documents().stream()
                .map(document -> new RetrievalResult(document, score(queryTokens, document.content()), bestExcerpt(queryTokens, document.content())))
                .filter(result -> result.score() > 0)
                .sorted(Comparator.comparingDouble(RetrievalResult::score).reversed()
                        .thenComparing(result -> result.document().id()))
                .limit(limit)
                .toList();
    }

    private double score(Set<String> queryTokens, String content) {
        Set<String> documentTokens = tokenize(content);
        long matches = queryTokens.stream().filter(documentTokens::contains).count();
        return matches / Math.sqrt(documentTokens.size());
    }

    private String bestExcerpt(Set<String> queryTokens, String content) {
        return Arrays.stream(content.split("\\R\\s*\\R"))
                .map(String::trim)
                .filter(paragraph -> !paragraph.isBlank())
                .max(Comparator.comparingLong(paragraph -> matchingTokenCount(queryTokens, paragraph)))
                .orElse(content.lines().findFirst().orElse(""));
    }

    private long matchingTokenCount(Set<String> queryTokens, String text) {
        Set<String> tokens = tokenize(text);
        return queryTokens.stream().filter(tokens::contains).count();
    }

    private Set<String> tokenize(String text) {
        var tokens = new LinkedHashSet<String>();
        for (String token : TOKEN_SPLITTER.split(text.toLowerCase(Locale.ROOT))) {
            if (token.length() > 2 && !STOP_WORDS.contains(token)) {
                tokens.add(token);
            }
        }
        return tokens;
    }
}
