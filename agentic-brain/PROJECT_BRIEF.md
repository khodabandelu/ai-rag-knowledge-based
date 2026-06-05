# Project Brief

## What I Built

Mini Company Knowledge Bot is a small Spring Boot API that answers questions using only local Markdown files in `docs/`.

The fictional company is NovaPay, a B2B payments provider. The knowledge base covers FAQ, leave policy, product overview, and support handling.

## MVP Scope

- Store company knowledge in at least three short text/Markdown files.
- Load documents at application startup.
- Retrieve relevant documents for a user question.
- Compose a source-grounded answer with confidence and excerpts.
- Expose an HTTP API:
  - `GET /health`
  - `GET /docs`
  - `POST /ask`
- Add tests for retrieval, answering, validation, and API behavior.

## Non-Goals

- No external vector database.
- No mandatory LLM API key.
- No UI beyond HTTP/curl examples.

## Extension Path

The `Retriever` and `AnswerService` interfaces are the seams for adding embeddings, OpenAI/Claude answer generation, streaming responses, user auth, or tenant-specific document stores.
