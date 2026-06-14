# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Spring Boot 4.1.0 backend for an insurance assistance platform. The core feature is a RAG (Retrieval-Augmented Generation) pipeline: documents are uploaded, parsed, embedded, and stored in pgvector, then queried via a local Ollama LLM to answer insurance-related questions.

- **Java 26**, Spring Boot 4.1.0, Spring AI 2.0.0-RC2
- **Auth**: Spring Security + JWT (JJWT 0.12.6) — stateless, token-based
- **Database**: PostgreSQL + pgvector (via `spring-ai-starter-vector-store-pgvector`), migrations managed by Flyway
- **LLM**: Ollama (local inference via `spring-ai-starter-model-ollama`)
- **Document parsing**: Apache Tika 3.2.3 (extracts text from uploaded files before embedding)

## Commands

```bash
# Build (skip tests)
./mvnw package -DskipTests

# Run the app
./mvnw spring-boot:run

# Run all tests (uses Testcontainers — Docker required)
./mvnw test

# Run a single test class
./mvnw test -Dtest=MyTestClass

# Run a single test method
./mvnw test -Dtest=MyTestClass#myMethod
```

## Architecture

The RAG flow connects several Spring AI building blocks:

1. **Document ingestion**: Tika parses uploaded files → text chunks → embedded via Ollama → stored in pgvector (`VectorStore`)
2. **Query**: User question → embedded → pgvector similarity search → top-k chunks injected as context → Ollama generates answer (`QuestionAnswerAdvisor` / `VectorStoreAdvisor`)
3. **Auth**: JWT filter on every request; Spring Security guards endpoints

Flyway migrations live in `src/main/resources/db/migration/`. Schema for pgvector (`vector` extension, `vector_store` table) must be initialized there — pgvector requires `CREATE EXTENSION vector` before JPA/Spring AI can manage the table.

## Testing

Tests use Testcontainers (`@Testcontainers` + `@Container` PostgreSQL) so no local database setup is needed — only Docker. The `contextLoads` test will fail without a running Ollama instance unless the AI auto-configuration is excluded or mocked in the test profile.
