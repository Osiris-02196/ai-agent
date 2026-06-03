# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

- **Build**: `./mvnw clean install -DskipTests`
- **Run**: `./mvnw spring-boot:run`
- **Run with local profile**: `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`
- **Test**: `./mvnw test`
- **Test single class**: `./mvnw test -Dtest=YuAiAgentApplicationTests`
- **Package**: `./mvnw clean package -DskipTests`

## Architecture

Spring Boot 3.5.14 + Spring AI Alibaba 1.1.2.0 application providing an AI-powered love counseling chatbot via DashScope (通义千问, `qwen-max` model).

### Package Structure

```
com.oxiris.yuaiagent
├── YuAiAgentApplication.java    # Spring Boot entry point
├── controller/
│   └── HealthController.java    # GET /api/health health check
├── app/
│   └── LoveApp.java             # Core chat logic with MessageChatMemoryAdvisor
└── resources/
    ├── application.yml          # Main config (port 8124, context-path /api, Knife4j/Swagger)
    └── application-local.yml    # Local overrides (API key, model config)
```

### Key Dependencies

- **spring-ai-alibaba-starter-dashscope** — DashScope AI model integration (`qwen-max`)
- **spring-ai-alibaba-agent-framework** — Agent/advisor framework (chat memory via `MessageChatMemoryAdvisor` with a 20-message sliding window)
- **Knife4j** — Swagger UI at `/api/swagger-ui.html`
- **Hutool** — General Java utility library
- **Lombok** — Boilerplate reduction

### Configuration Notes

- API key and model config live in `application-local.yml` (activated via `spring.profiles.active: local` in main config)
- Server port: 8124, context-path: `/api`
- Swagger API docs at `/api/v3/api-docs`, UI at `/api/swagger-ui.html`

---

## Behavioral Guidelines

### 1. Think Before Coding
Don't assume. Don't hide confusion. Surface tradeoffs.

Before implementing:
- State your assumptions explicitly. If uncertain, ask.
- If multiple interpretations exist, present them — don't pick silently.
- If a simpler approach exists, say so. Push back when warranted.
- If something is unclear, stop. Name what's confusing. Ask.

### 2. Simplicity First
Minimum code that solves the problem. Nothing speculative.

- No features beyond what was asked.
- No abstractions for single-use code.
- No "flexibility" or "configurability" that wasn't requested.
- No error handling for impossible scenarios.
- If you write 200 lines and it could be 50, rewrite it.
- Ask yourself: "Would a senior engineer say this is overcomplicated?" If yes, simplify.

### 3. Surgical Changes
Touch only what you must. Clean up only your own mess.

When editing existing code:
- Don't "improve" adjacent code, comments, or formatting.
- Don't refactor things that aren't broken.
- Match existing style, even if you'd do it differently.
- If you notice unrelated dead code, mention it — don't delete it.
- When your changes create orphans: remove imports/variables/functions that YOUR changes made unused. Don't remove pre-existing dead code unless asked.
- The test: Every changed line should trace directly to the user's request.

### 4. Goal-Driven Execution
Define success criteria. Loop until verified.

Transform tasks into verifiable goals:
- "Add validation" → "Write tests for invalid inputs, then make them pass"
- "Fix the bug" → "Write a test that reproduces it, then make it pass"
- "Refactor X" → "Ensure tests pass before and after"
- For multi-step tasks, state a brief plan with verify steps.

Success criteria: fewer unnecessary changes in diffs, fewer rewrites due to overcomplication, and clarifying questions come before implementation rather than after mistakes.
