[README.md](https://github.com/user-attachments/files/32456201/README.md)
# mine-ai-agent

基于 **Spring Boot + Spring AI Alibaba/DashScope** 的多智能体（Multi-Agent）示例项目。项目内包含两个智能体：

- **恋爱大师（LoveApp）**：面向情感咨询的智能体，具备本地文件会话记忆、RAG 知识库检索、工具调用和 MCP 扩展能力。
- **超级智能体（MineManus）**：面向通用复杂任务求解的智能体，采用 ReAct（Think → Act）持续思考模式，可自主规划并调用多种工具完成任务。

> 说明：
> - `src/main/java/com/cjh/mineaiagent/demo/**` 是实践用 demo 模块，不属于核心架构，下文架构图不包含。
> - `mine-ai-agent-frontend` 是基于 AI 生成的前端演示页面，仅作简单介绍。

---

## 核心特性

| 能力 | 恋爱大师（LoveApp） | 超级智能体（MineManus） |
| --- | --- | --- |
| 会话记忆 | `FileBaseChatMemory` 按 `chatId` 持久化到本地文件 | 在 `BaseAgent.messageList` 中维护当前运行上下文 |
| 持续思考 | 普通对话/检索/工具调用，无 ReAct 循环 | 继承 `ReActAgent`，实现 `think()` + `act()` 循环 |
| 工具调用 | 支持，通过 Spring AI `ToolCallback[]` | 支持，通过自定义 `ToolCallingManager` 执行 |
| RAG 知识库 | ✅ 本地文档向量检索 + 可选云知识库/PgVector | ❌ 未内置 RAG，主要靠工具解决外部信息获取 |
| 流式输出 | ✅ SSE / Flux / SseEmitter | ✅ SseEmitter |

---

## 架构图

```mermaid
flowchart TB
    subgraph Frontend["Vue 3 前端（AI 生成）"]
        UI["Home / LoveChat / ManusChat"]
    end

    subgraph Backend["Spring Boot 后端 :8123/api"]
        API["AIController<br/>REST / SSE"]
        LoveApp["恋爱大师 LoveApp"]
        MineManus["超级智能体 MineManus"]
        AgentCore["Agent 核心<br/>BaseAgent -> ReActAgent -> ToolCallAgent"]
        FileMemory["FileBaseChatMemory<br/>本地文件会话记忆 tmp/chat-memory"]
        LocalRAG["SimpleVectorStore<br/>本地 Markdown 文档 RAG"]
        CloudRAG["阿里云 DashScope/PgVector<br/>知识库（可选/注释）"]
        ToolSet["ToolCallback[]<br/>文件/终端/网页/搜索/PDF 等"]
        MCPClient["Spring AI MCP Client"]
    end

    subgraph External["外部依赖"]
        DashScope["通义千问 DashScope<br/>ChatModel / EmbeddingModel"]
        WebTools["搜索 / 网页 / 下载 / 终端 / PDF"]
        MCPServers["AMap MCP<br/>图片搜索 MCP"]
    end

    UI --> API
    API --> LoveApp
    API --> MineManus

    LoveApp --> FileMemory
    LoveApp --> LocalRAG
    LoveApp --> CloudRAG
    LoveApp --> ToolSet
    LoveApp --> MCPClient

    MineManus --> AgentCore
    AgentCore --> ToolSet

    LocalRAG --> DashScope
    ToolSet --> WebTools
    MCPClient --> MCPServers
    AgentCore --> DashScope
    LoveApp --> DashScope
```

---

## 技术栈

| 分类 | 技术 |
| --- | --- |
| 后端框架 | Java 21、Spring Boot 3.5.8、Spring MVC |
| AI 框架 | Spring AI Alibaba 1.1.2.0、DashScope SDK、Spring AI MCP Client |
| 大模型 | 通义千问 DashScope（qwen-max） |
| RAG | Spring AI `SimpleVectorStore`、`MarkdownDocumentReader`、`RetrievalAugmentationAdvisor`、可选 PgVector |
| 会话记忆 | 自定义 `FileBaseChatMemory` + Kryo 序列化 |
| 工具相关 | Spring AI `@Tool`、Hutool、Jsoup、iText PDF、SearchAPI |
| 前端 | Vue 3、Vite、Vue Router、Axios |
| 构建部署 | Maven、Docker、Nginx |

---

## 核心模块说明

```text
src/main/java/com/cjh/mineaiagent/
├── agent/
│   ├── BaseAgent.java          # 智能体抽象基类：状态管理、run/runStream、消息列表
│   ├── ReActAgent.java         # ReAct 抽象：step = think() + act()
│   ├── ToolCallAgent.java      # 工具调用智能体：维护工具上下文并执行工具调用
│   └── MineManus.java          # 超级智能体（MineManus）
├── app/
│   └── LoveApp.java            # 恋爱大师应用：对话、RAG、工具、MCP、流式输出
├── chatmemory/
│   └── FileBaseChatMemory.java # 基于 Kryo 的本地文件 ChatMemoryRepository
├── rag/
│   ├── LoveAppDocumentLoader.java          # 从 classpath:document/*.md 加载知识文档
│   ├── LoveAppVectorStoreConfig.java       # 构建本地 SimpleVectorStore
│   ├── LoveAppRagCostumeAdvisorFactory.java# 自定义 RAG 检索 Advisor（按 status 过滤）
│   ├── LoveAppRagCloudAdvisorConfig.java   # 阿里云 DashScope 云知识库检索（可选）
│   ├── PgVectorVectorStoreConfig.java      # PgVector 配置（当前注释，可选）
│   └── QueryReWriter.java                  # 查询改写
├── tools/
│   ├── FileOperationTool.java
│   ├── ResourceDownloadTool.java
│   ├── TerminalOperationTool.java
│   ├── WebScrapingTool.java
│   ├── WebSearchTool.java
│   ├── PDFGenerationTool.java
│   └── TerminateTool.java
├── advisor/
│   ├── MyLoggerAdvisor.java    # 请求/响应日志
│   └── ReReadingAdvisor.java   # Re-Reading 示例（注释状态）
├── controller/
│   ├── AIController.java       # 恋爱大师/超级智能体 API
│   └── HealthController.java
└── demo/                       # 非核心 demo，不入架构图
```

其他目录：

- `mine-ai-agent-frontend/`：Vue 3 前端，包含首页、恋爱大师聊天页、MineManus 聊天页。
- `mine_image_search_mcp_server/`：独立的图片搜索 MCP Server，可作为外部 MCP 工具接入。

---

## 主要 API

后端统一前缀为 `/api`，Swagger UI 默认地址：`http://localhost:8123/api/swagger-ui.html`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/ai/love_app/chat/sync?message=&chatId=` | 恋爱大师同步对话 |
| GET | `/ai/love_app/chat/sse?message=&chatId=` | 恋爱大师 SSE 流式对话 |
| GET | `/ai/love_app/app/chat/server_sent_event` | 恋爱大师 ServerSentEvent 流式输出 |
| GET | `/ai/love_app/app/chat/sse_emitter` | 恋爱大师 SseEmitter 流式输出 |
| GET | `/ai/manus/chat?message=` | 超级智能体 ReAct 对话（SSE） |
| GET | `/health/check` | 健康检查 |

> `LoveApp` 还内置 `doChatWithRag`、`doChatWithTools`、`doChatWithMcp` 等方法，可按需扩展为独立接口。

---

## RAG 实现说明

项目内保留了两套 RAG 思路：

1. **本地知识文档（当前默认启用）**
   - 从 `src/main/resources/document/*.md` 读取恋爱知识文档。
   - 使用 `MarkdownDocumentReader` 解析，并通过 `MyKeyWordEnricher` 丰富文档关键词。
   - 使用 DashScope Embedding 构建 `SimpleVectorStore`。
   - 通过 `LoveAppRagCostumeAdvisorFactory` 按 `status`（如“单身”）过滤检索结果，提升命中准确性。

2. **阿里云知识库 / PgVector（可选或注释状态）**
   - `LoveAppRagCloudAdvisorConfig` 提供了基于 DashScope Document Retriever 的云知识库检索。
   - `PgVectorVectorStoreConfig` 保留了阿里云 PostgreSQL/PgVector 向量库配置（当前注释）。
   - 可根据实际环境启用其中一种，避免同时开启多套 RAG 造成逻辑混乱。

---

## 快速启动

### 后端

```bash
# 配置 src/main/resources/application-local.yml 中的 DashScope API Key
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

默认端口：`8123`，接口前缀：`/api`。

### 前端（可选）

```bash
cd mine-ai-agent-frontend
npm install
npm run dev
```

### MCP Server（可选）

```bash
cd mine_image_search_mcp_server
mvn clean package -DskipTests
# 按需以 stdio 或 SSE 方式启动
```

---

## 注意事项

- `demo` 包中的代码仅用于技术验证，不属于本项目核心业务逻辑。
- 前端页面由 AI 辅助生成，主要用于演示后端智能体能力。
