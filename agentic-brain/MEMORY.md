# Memory

## Decisions

- Chose a simple API instead of CLI or UI because the expected role emphasizes backend architecture and integrations.
- Made retrieval deterministic by default to keep the project runnable without vendor credentials.
- Separated `Retriever` and `AnswerService` so an LLM-backed RAG implementation can be introduced behind the same contracts.
- Added Spring AI/OpenAI as a profile-based `AnswerService`, not inside the controller.
- Added lightweight in-memory session history so follow-up questions can carry context without introducing a database.
- Replaced `.md`-only document loading with Apache Tika extraction and a functional Reactor `Flux` ingestion pipeline.
- Added real vector retrieval using Spring AI PGvector, OpenAI embeddings, and Docker Compose-managed Postgres/pgvector.
- Added deterministic fallback policy so unknown questions do not produce random AI answers.
- Replaced custom map-based conversation memory with Spring AI `MessageWindowChatMemory` through a small adapter service.
- Externalized prompt templates into resource files because prompt text should be testable, reusable, and reviewable outside Java code.
- Kept Markdown docs in root-level `docs/` to satisfy the assignment and duplicated them under resources as a packaging fallback.

## Corrections and Course Changes

- Initial generated Spring project asked for Java 26. Local runtime is Java 21, so the build was corrected to Java 21.
- The starter included OpenAI/Spring AI references. The first MVP kept OpenAI optional to avoid a broken demo when no API key is available.
- Added Spring AI later as an optional `openai` profile because the task allows ChatGPT/OpenAI usage and the backend abstraction was already prepared for it.
- Added validation and API exception handling after defining the `/ask` contract so bad input returns a clear 400 response.
- Disabled non-chat Spring AI model auto-configurations in local/openai properties because the OpenAI starter also includes speech, transcription, image, embedding, and moderation auto-configurations.

## Lessons

- For hiring tests, deterministic behavior and easy review matter more than a flashy LLM integration.
- Source excerpts are important because they make answer quality inspectable.
- Keeping agent context in the repo reduces handoff cost for the next AI coding session.
- API keys must be provided through environment variables and never committed to Git.
