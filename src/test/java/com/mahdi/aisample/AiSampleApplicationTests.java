package com.mahdi.aisample;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AiSampleApplicationTests {
    @LocalServerPort
    private int port;

    @Test
    void healthEndpointIsAvailable() {
        webTestClient().get()
                .uri("/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }

    @Test
    void askEndpointReturnsAnswerWithSources() {
        webTestClient().post()
                .uri("/ask")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"question\":\"How fast should critical incidents be escalated?\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> org.assertj.core.api.Assertions.assertThat(body)
                        .contains("15 minutes")
                        .contains("support-guide.md"));
    }

    @Test
    void askEndpointRejectsBlankQuestions() {
        webTestClient().post()
                .uri("/ask")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"question\":\"\"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.error").isEqualTo("question must not be blank");
    }

    private WebTestClient webTestClient() {
        return WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }
}
