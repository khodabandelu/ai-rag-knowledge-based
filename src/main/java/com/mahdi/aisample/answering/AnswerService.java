package com.mahdi.aisample.answering;

public interface AnswerService {
    AnswerResponse answer(String question, String requestedSessionId);
}
