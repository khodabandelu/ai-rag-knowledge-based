# Memory

## Decisions

- Chose a simple API instead of CLI or UI because the expected role emphasizes backend architecture and integrations.
- Made retrieval deterministic to keep the project runnable without vendor credentials.
- Separated `Retriever` and `AnswerService` so an LLM-backed RAG implementation can be introduced later behind the same contracts.
- Kept Markdown docs in root-level `docs/` to satisfy the assignment and duplicated them under resources as a packaging fallback.

## Corrections and Course Changes

- Initial generated Spring project asked for Java 26. Local runtime is Java 21, so the build was corrected to Java 21.
- The starter included OpenAI/Spring AI references, but the MVP removed mandatory OpenAI usage to avoid a broken demo when no API key is available.
- Added validation and API exception handling after defining the `/ask` contract so bad input returns a clear 400 response.

## Lessons

- For hiring tests, deterministic behavior and easy review matter more than a flashy LLM integration.
- Source excerpts are important because they make answer quality inspectable.
- Keeping agent context in the repo reduces handoff cost for the next AI coding session.
