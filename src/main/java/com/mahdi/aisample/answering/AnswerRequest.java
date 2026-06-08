package com.mahdi.aisample.answering;

import jakarta.validation.constraints.NotBlank;

public record AnswerRequest(@NotBlank String question, String sessionId) {
}
