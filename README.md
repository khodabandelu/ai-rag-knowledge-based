# Mini Company Knowledge Bot

A small Spring Boot API that answers questions from a local company knowledge base in `docs/`.

The default runtime is deterministic and does not require an API key. The `openai` profile uses real vector retrieval with Spring AI PGvector, OpenAI embeddings, Docker Compose-managed Postgres/pgvector, Spring AI chat memory, and OpenAI chat generation. The LLM is only used after retrieval passes a relevance gate. If retrieval is empty/weak, or if the model call fails or returns blank output, the API returns a deterministic fallback instead of an invented answer.

## MVP

- Load documents from `docs/` using Apache Tika, not extension-specific Markdown assumptions
- Chunk extracted text and retrieve relevant chunks with keyword scoring in local mode or PGvector similarity search in OpenAI mode
- Return an answer, confidence, and source excerpts
- Expose a small HTTP API
- Support Spring AI/OpenAI answer generation with PGvector-backed retrieval and deterministic no-answer fallback
- Include agent context, memory, tasks, and evaluation cases under `agentic-brain/`

## Run Locally Without OpenAI

```bash
./gradlew bootRun
```

This uses the default `local` profile and the deterministic `RetrievalAnswerService`.

## Run With Spring AI/OpenAI and PGvector

Do not commit API keys. Docker Desktop must be installed and running because Spring Boot Docker Compose starts the `pgvector/pgvector:pg16` service from `compose.yaml`. Put the key in an environment variable:

```bash
export OPENAI_API_KEY='your-api-key'
./gradlew bootRun --args='--spring.profiles.active=openai'
```

OpenAI and vector-store settings live in `src/main/resources/application-openai.properties`:

```properties
spring.ai.model.chat=openai
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.model=gpt-4o-mini
spring.ai.openai.chat.temperature=0.2
spring.ai.openai.embedding.model=text-embedding-3-small
spring.ai.vectorstore.type=pgvector
spring.ai.vectorstore.pgvector.initialize-schema=true
```

## Test

```bash
./gradlew test
```

Tests run in local mode and do not call OpenAI.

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
  -d '{"question":"How fast should critical incidents be escalated?","sessionId":"demo-session"}'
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
- `docs`: Flux-based ingestion pipeline, Tika text extraction, title resolution, and chunking
- `retrieval`: retrieval interface, local keyword scorer, PGvector retriever, and startup vector indexer
- `answering`: answer contract, deterministic answer service, Spring AI/OpenAI answer service, and Spring AI `ChatMemory` adapter
- `prompts`: external prompt templates loaded from `src/main/resources/prompts`

This keeps retrieval and answering independent from Spring WebFlux execution details. The controller depends only on `AnswerService`, so switching between local and OpenAI modes does not change the API. Document ingestion uses a functional Reactor `Flux` pipeline: scan source files, extract text, resolve title, and chunk content. In the `openai` profile, `VectorIndexService` embeds those chunks and stores them in PGvector before retrieval.

## AI Coding Usage

I used Codex as the AI coding assistant for scaffolding, refactoring, test coverage, and adding the Spring AI integration behind the existing backend abstraction.

Manual corrections made during the session:

- Changed Java toolchain from 26 to 21 to match the local runtime.
- Added root-level `docs/` because the test explicitly requires it.
- Kept local deterministic retrieval as the default path so the project runs without credentials.
- Added Spring AI/OpenAI as an optional profile instead of hard-wiring it into the controller.
- Replaced Markdown-only loading with a Tika-backed Flux ingestion pipeline.
- Externalized OpenAI prompt templates into `src/main/resources/prompts` and render them via `PromptTemplateRenderer`.
- Added Spring AI PGvector as the real vector store, backed by Docker Compose.
- Added deterministic fallback behavior for empty/weak retrieval and model-call failures.
- Replaced custom conversation memory storage with Spring AI `MessageWindowChatMemory`.
- Kept answer generation source-grounded instead of free-form to avoid hallucinated company policy.
- Disabled non-chat Spring AI model auto-configurations so local tests do not require OpenAI credentials.

## Suggested Demo Screenshots

Capture these for submission:

1. `./gradlew test` passing
2. `./gradlew bootRun` running in local mode
3. `curl http://localhost:8080/docs`
4. `curl -s http://localhost:8080/ask -H 'Content-Type: application/json' -d '{"question":"How many vacation days do employees get?"}'`
5. Optional: `./gradlew bootRun --args='--spring.profiles.active=openai'` with `OPENAI_API_KEY` set
6. Git history showing at least five meaningful commits
