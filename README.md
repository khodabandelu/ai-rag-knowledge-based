# Mini Company Knowledge Bot

A small Spring Boot API that answers questions from a local company knowledge base in `docs/`.

The project is intentionally deterministic: it does not require an LLM API key. Retrieval and answer composition are separated from the HTTP layer so the answering engine can later be replaced by an LLM-backed RAG flow without changing the API contract.

## MVP

- Load Markdown documents from `docs/`
- Retrieve the most relevant documents with keyword scoring
- Return an answer, confidence, and source excerpts
- Expose a small HTTP API
- Include agent context, memory, tasks, and evaluation cases under `agentic-brain/`

## Run

```bash
./gradlew bootRun
```

## Test

```bash
./gradlew test
```

## API

### Health

```bash
curl http://localhost:8080/health
```

### List Documents

```bash
curl http://localhost:8080/docs
```

### Ask a Question

```bash
curl -s http://localhost:8080/ask \
  -H 'Content-Type: application/json' \
  -d '{"question":"How fast should critical incidents be escalated?"}'
```

Example response:

```json
{
  "question": "How fast should critical incidents be escalated?",
  "answer": "Based on the company documents: Critical production incidents must be escalated to the on-call backend engineer within 15 minutes.",
  "confidence": 0.45,
  "sources": [
    {
      "id": "support-guide.md",
      "title": "NovaPay Support Guide",
      "score": 1.12,
      "excerpt": "Critical production incidents must be escalated to the on-call backend engineer within 15 minutes."
    }
  ]
}
```

## Architecture

- `api`: REST controllers and exception handling only
- `docs`: knowledge document model and document loading
- `retrieval`: retrieval interface and keyword scorer
- `answering`: answer contract and answer composition service

This keeps retrieval and answering independent from Spring WebFlux execution details.

## AI Coding Usage

I used Codex as the AI coding assistant for scaffolding, refactoring, and test coverage. I kept the deterministic retrieval design manually because an LLM-only answer path would make the test harder to run and evaluate without API keys.

Manual corrections made during the session:

- Changed Java toolchain from 26 to 21 to match the local runtime.
- Added root-level `docs/` because the test explicitly requires it.
- Removed the unused OpenAI dependency path from the MVP because the bot should run locally without credentials.
- Kept answer generation source-grounded instead of free-form to avoid hallucinated company policy.

## Suggested Demo Screenshots

Capture these for submission:

1. `./gradlew test` passing
2. `./gradlew bootRun` running
3. `curl http://localhost:8080/docs`
4. `curl -s http://localhost:8080/ask -H 'Content-Type: application/json' -d '{"question":"How many vacation days do employees get?"}'`
5. Git history showing at least five meaningful commits
