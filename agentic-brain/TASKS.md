# Tasks

## Completed

- Created local NovaPay knowledge documents, including Markdown and plain text examples.
- Implemented extension-agnostic document loading from `docs/` with classpath fallback.
- Implemented Apache Tika text extraction, document chunking, and keyword retrieval with stop-word filtering.
- Implemented source-grounded deterministic answer composition.
- Added optional Spring AI/OpenAI answer generation behind the `AnswerService` interface.
- Added lightweight in-memory conversation memory with optional `sessionId` support.
- Added profile-based runtime modes: default `local` and optional `openai`.
- Added OpenAI-assisted document title resolution in the `openai` profile.
- Added real vector retrieval using Spring AI PGvector and Docker Compose.
- Added deterministic fallback policy for empty/weak retrieval and model failures.
- Externalized answer and title prompt templates under `src/main/resources/prompts`.
- Added REST endpoints for health, document listing, and asking questions.
- Added request validation and API error handling.
- Added unit and integration tests.
- Added README and agentic-brain documentation.

## Remaining

- Add GitHub remote and push the repository.
- Record a 2 to 3 minute demo video or capture screenshots.
- Optionally add Dockerfile for reviewer convenience.
- Optionally replace keyword retrieval with embeddings while keeping deterministic fallback.
- Optionally add chat session memory for follow-up questions.
