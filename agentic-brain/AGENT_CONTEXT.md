# Agent Context

## Project Summary

This repository is a Spring Boot 4 / Java 21 API for a deterministic company knowledge bot. It answers from local Markdown documents under `docs/`.

## Important Paths

- `docs/`: source company knowledge files used by the app during local runs.
- `src/main/resources/docs/`: fallback packaged docs.
- `src/main/java/com/mahdi/aisample/api`: HTTP API layer.
- `src/main/java/com/mahdi/aisample/docs`: document model and loading.
- `src/main/java/com/mahdi/aisample/retrieval`: retrieval abstraction and keyword implementation.
- `src/main/java/com/mahdi/aisample/answering`: answer contract and answer composition.
- `src/test/java/com/mahdi/aisample`: unit and API tests.

## Run Commands

```bash
./gradlew test
./gradlew bootRun
```

## Design Rules for Future Agents

- Keep HTTP controllers thin.
- Do not put retrieval logic in controllers.
- Do not add an LLM dependency unless the local deterministic path remains usable.
- Add tests for each behavior change.
- If adding new docs, update `agentic-brain/EVALS.md` with at least one question.

## Known Environment Detail

The local machine has Java 21. The Gradle toolchain should stay at Java 21 unless the environment changes.
