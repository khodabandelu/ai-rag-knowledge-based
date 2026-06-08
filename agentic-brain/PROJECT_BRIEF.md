# Project Brief

## What I Built

Mini Company Knowledge Bot is a small Spring Boot API that answers questions using local documents in `docs/`.

The fictional company is NovaPay, a B2B payments provider. The knowledge base covers FAQ, leave policy, product overview, and support handling.

The application has two answer modes:

- `local`: deterministic keyword retrieval and source-grounded answer composition. This is the default and requires no API key.
- `openai`: Spring AI/OpenAI answer generation using PGvector similarity search, retrieved source chunks, and recent conversation memory as prompt context. This requires `OPENAI_API_KEY`, Docker Desktop, and the `openai` profile.

## MVP Scope

- Store company knowledge in at least three short files with mixed document extensions.
- Load documents at application startup through a Reactor `Flux` ingestion pipeline.
- Extract text with Apache Tika, chunk documents, and retrieve relevant chunks for a user question.
- Compose a source-grounded answer with confidence and excerpts.
- Use Spring AI/OpenAI to write the final answer from PGvector-retrieved context in `openai` mode.
- Return a deterministic no-answer fallback when retrieval is empty/weak or model generation fails.
- Maintain lightweight in-memory session history for follow-up context.
- Expose an HTTP API:
  - `GET /health`
  - `GET /docs`
  - `POST /ask`
- Add tests for retrieval, answering, validation, and API behavior.

## Non-Goals

- No managed external vector database; local PGvector runs through Docker Compose.
- No mandatory LLM API key for the default demo path.
- No UI beyond HTTP/curl examples.

## Extension Path

The `Retriever` and `AnswerService` interfaces are the seams for adding embeddings, persistent vector storage, streaming responses, user auth, tenant-specific document stores, or chat session memory.
