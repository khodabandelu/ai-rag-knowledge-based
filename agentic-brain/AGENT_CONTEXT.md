# Agent Context

## Project Summary

This repository is a Spring Boot 4 / Java 21 API for a company knowledge bot. It answers from local documents under `docs/`; extraction is handled by Apache Tika and ingestion is a Reactor `Flux` pipeline.

The default profile is `local`, which uses deterministic retrieval and answer composition. The optional `openai` profile uses Spring AI PGvector for similarity retrieval, OpenAI embeddings, and Spring AI `ChatClient` for source-grounded answers.

## Important Paths

- `docs/`: source company knowledge files used by the app during local runs.
- `src/main/resources/docs/`: fallback packaged docs.
- `src/main/resources/application.properties`: default local configuration.
- `src/main/resources/application-openai.properties`: Spring AI/OpenAI and PGvector configuration.
- `compose.yaml`: Docker Compose service for local Postgres with pgvector.
- `src/main/java/com/mahdi/aisample/api`: HTTP API layer.
- `src/main/java/com/mahdi/aisample/docs`: document model, Tika extraction, Flux ingestion, title resolution, and chunking.
- `src/main/java/com/mahdi/aisample/retrieval`: retrieval abstraction, keyword retriever, vector retriever, and vector indexer.
- `src/main/java/com/mahdi/aisample/answering`: answer contract, local answer service, OpenAI answer service, and Spring AI chat memory adapter.
- `src/main/resources/prompts`: OpenAI prompt templates for answering and title resolution.
- `src/test/java/com/mahdi/aisample`: unit and API tests.

## Run Commands

```bash
./gradlew test
./gradlew bootRun
```

To run with OpenAI:

```bash
export OPENAI_API_KEY='your-api-key'
./gradlew bootRun --args='--spring.profiles.active=openai'
# Requires Docker Desktop for PGvector
```

## Design Rules for Future Agents

- Keep HTTP controllers thin.
- Do not put retrieval logic in controllers.
- Keep the local deterministic path usable even when adding LLM features.
- Use Spring AI `ChatMemory` abstractions for chat history; do not reintroduce custom map-based memory.
- Do not let OpenAI answer when retrieval is empty or weak; use `DeterministicAnswerComposer.notFound`.
- If OpenAI fails or returns blank output, fall back to `DeterministicAnswerComposer.composeExtractiveAnswer`.
- Do not reintroduce Java text-block prompts or large inline prompt strings; use `src/main/resources/prompts` templates.
- Do not commit API keys or secrets.
- Add tests for each behavior change.
- If adding new docs, update `agentic-brain/EVALS.md` with at least one question.

## Known Environment Detail

The local machine has Java 21. The Gradle toolchain should stay at Java 21 unless the environment changes.
