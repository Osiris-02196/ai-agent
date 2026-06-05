# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

- **Build**: `./mvnw clean install -DskipTests`
- **Run**: `./mvnw spring-boot:run`
- **Run with local profile**: `./mvnw spring-boot:run -Dspring-boot.run.profiles=local`
- **Test all**: `./mvnw test`
- **Test single class**: `./mvnw test -Dtest=YuAiAgentApplicationTests`
- **Package**: `./mvnw clean package -DskipTests`
- **Dependency tree**: `./mvnw dependency:tree`
- **Build MCP server**: `cd yu-image-search-mcp-server && ../mvnw clean package -DskipTests`

## Architecture

Spring Boot 3.5.14 + Spring AI Alibaba 1.1.2.0 multi-module project.
Main module (`yu-ai-agent`) provides an AI agent system via DashScope (通义千问, `qwen-max`).
Sub-module (`yu-image-search-mcp-server`) provides an MCP server for image search.

### Module: yu-ai-agent (main)

```
com.oxiris.yuaiagent
├── agent/                    # Agent 继承体系：自主思考-行动循环
│   ├── BaseAgent.java        # 抽象基类：状态管理(IDLE→RUNNING→FINISHED→ERROR)，step 循环(maxSteps)，消息列表维护
│   ├── ReActAgent.java       # ReAct 模式：step() = think() + act() 组合
│   ├── ToolCallAgent.java    # 核心实现：think() 调模型→解析 tool_calls，act() 通过 ToolCallingManager 执行
│   ├── YuManus.java          # 面向用户的 Agent Bean，注入所有工具和 ChatModel
│   └── model/AgentState.java # IDLE/RUNNING/FINISHED/ERROR
├── tools/                    # @Tool 注解的工具类，通过 ToolRegistration 集中注册为 ToolCallback[] Bean
│   ├── ToolRegistration.java # @Configuration + @Bean，用 ToolCallbacks.from() 统一注册
│   ├── WebSearchTool.java    # searchapi.io 百度搜索
│   ├── WebScrapingTool.java  # Jsoup 抓取网页纯文本
│   ├── FileOperationTool.java# 文件读写
│   ├── ResourceDownloadTool.java # URL 资源下载
│   ├── TerminalOperationTool.java # 终端命令执行
│   ├── PDFGenerationTool.java    # iText PDF 生成（含中文字体）
│   └── TerminateTool.java    # 终止工具，智能体完成任务后主动结束
├── app/
│   └── LoveApp.java          # ChatClient-based 传统对话（多轮记忆 + RAG + 工具调用 + MCP）
├── advisor/
│   ├── MyLoggerAdvisor.java  # 自定义日志 Advisor，打印请求/响应
│   └── ReReadingAdvisor.java # 推理增强 Advisor
├── chatmemory/
│   └── FileBasedChatMemory.java # Kryo 序列化文件存储的 ChatMemory
├── rag/                      # 检索增强生成多种实现
│   ├── LoveAppVectorStoreConfig.java / PgVectorVectorStoreConfig.java
│   ├── LoveAppDocumentLoader.java / MyTokenTextSplitter.java / MyKeywordEnricher.java
│   ├── QueryRewriter.java    # 查询重写
│   ├── LoveAppRagCloudAdvisorConfig.java / LoveAppRagCustomAdvisorFactory.java
│   └── LoveAppContextualQueryAugmenterFactory.java
└── controller/
    └── HealthController.java # GET /api/health → "ok"
```

### Module: yu-image-search-mcp-server

独立的 Spring Boot MCP 服务端，通过 MCP 协议提供图片搜索工具 (`ImageSearchTool`)，支持 SSE 和 stdio 两种传输模式。

### Configuration

- **`application.yml`**: 主配置（端口 8124, context-path /api, Knife4j/Swagger, logging）
- **`application-local.yml`**: 本地覆盖（API key, 模型, PGVector 数据源, AMap MCP key, searchapi key）
- **`mcp-servers.json`**: 配置 stdio MCP 客户端连接 yu-image-search-mcp-server
- AI API key 和数据库密码在 `application-local.yml`（已 gitignore）

### Key Patterns

- **工具注册**: `ToolCallbacks.from(obj1, obj2, ...)` → `ToolCallback[]` Bean，通过 `@Tool` 注解发现方法
- **Agent 工具执行**: `ToolCallAgent` 设 `internalToolExecutionEnabled=false`，自己通过 `ToolCallingManager.executeToolCalls()` 手动管理工具调用和消息上下文
- **两套对话模式**: `LoveApp` 用 ChatClient 标准 API（适合简单问答+RAG），`YuManus` 用 Agent 自主循环（适合多步复杂任务）
- **ChatClient 方法选择**: `ToolCallback[]` 类型必须用 `.toolCallbacks()` 而非 `.tools()`
- **MCP 客户端**: 通过 `spring-ai-starter-mcp-client` 连接，支持 SSE（高德地图）和 stdio（图片搜索）

### Dependencies

- **spring-ai-alibaba-starter-dashscope** — DashScope AI 模型集成
- **spring-ai-alibaba-agent-framework** — Agent 框架（ToolCallingManager, ToolCallback 等）
- **Knife4j** — Swagger UI at `/api/swagger-ui.html`
- **Hutool** — HTTP 请求、文件操作等通用工具
- **iText** — PDF 生成
- **Jsoup** — 网页抓取解析
- **Kryo** — ChatMemory 文件序列化
- **PGVector** — 向量数据库（HNSW 索引, 1024 维, COSINE_DISTANCE）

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