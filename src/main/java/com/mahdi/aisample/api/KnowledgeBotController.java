package com.mahdi.aisample.api;

import com.mahdi.aisample.answering.AnswerRequest;
import com.mahdi.aisample.answering.AnswerResponse;
import com.mahdi.aisample.answering.AnswerService;
import com.mahdi.aisample.docs.KnowledgeBase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
public class KnowledgeBotController {
    private final AnswerService answerService;
    private final KnowledgeBase knowledgeBase;

    public KnowledgeBotController(AnswerService answerService, KnowledgeBase knowledgeBase) {
        this.answerService = answerService;
        this.knowledgeBase = knowledgeBase;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/docs")
    public Map<String, Object> docs() {
        var sourceDocuments = knowledgeBase.documents().stream()
                .collect(Collectors.toMap(
                        document -> document.sourceId(),
                        Function.identity(),
                        (left, right) -> left
                ))
                .values()
                .stream()
                .sorted(Comparator.comparing(document -> document.sourceId()))
                .map(document -> Map.of("id", document.sourceId(), "title", document.title()))
                .toList();

        return Map.of(
                "count", sourceDocuments.size(),
                "documents", sourceDocuments,
                "chunks", knowledgeBase.documents().size()
        );
    }

    @PostMapping("/ask")
    public AnswerResponse ask(@Valid @RequestBody AnswerRequest request) {
        return answerService.answer(request.question(), request.sessionId());
    }
}
