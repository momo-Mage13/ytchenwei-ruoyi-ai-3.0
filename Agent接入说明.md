# 硅基流动统一模型接入说明
---
## 1. 结论

- 业务模块调用模型：直接注入 `ILlmGatewayService` 调用，不需要自己实现模型类。
- 只有在"新增新的模型供应商协议"时，才需要新增 `IChatService` 实现。
- 硅基流动已经接入，分类值是：`siliconflow`。
- **RAG 能力**：通过嵌入模型 + 向量检索 + Prompt 组装实现知识增强问答，见第6节。
- **工具调用能力**：通过 `ChatRequest.tools` 字段传入函数定义，模型可决定是否调用外部工具，见第7节。

---

## 2. 统一调用入口

### 2.1 核心接口

| 接口 | 路径 | 说明 |
|------|------|------|
| `ILlmGatewayService` | `ruoyi-modules-api/ruoyi-chat-api/.../service/ILlmGatewayService.java` | 统一 LLM 调用网关 |
| `LlmStreamListener` | `ruoyi-modules-api/ruoyi-chat-api/.../service/LlmStreamListener.java` | 流式回调监听器 |

### 2.2 核心方法

```java
public interface ILlmGatewayService {

    /** 流式调用（异步） */
    void stream(ChatRequest chatRequest, LlmStreamListener streamListener);

    /** 同步调用（默认超时 120s） */
    String invoke(ChatRequest chatRequest);

    /** 同步调用（自定义超时，毫秒） */
    String invoke(ChatRequest chatRequest, long timeoutMillis);
}
```

### 2.3 LlmStreamListener 回调说明

```java
public interface LlmStreamListener {
    default void onStart(String modelName, String category) {}   // 开始
    default void onTrace(String stage, String detail) {}         // 轨迹（路由、完成等）
    void onChunk(String chunk);                                  // 增量分片
    default void onComplete(String fullText) {}                  // 完成
    default void onError(String errorMessage, Throwable t) {}    // 失败
}
```

### 2.4 网关内部路由机制

```
ChatRequest.model
  ↓
IChatModelService.selectModelByName(model) → ChatModelVo
  ↓
ChatModelVo.category → ChatServiceFactory.getOriginalService(category) → IChatService
  ↓
IChatService.chat(chatRequest, emitter) → 调用具体供应商 API
```

网关实现类 `LlmGatewayServiceImpl` 完成以下工作：
1. 校验 `model` 和 `messages` 不为空
2. 根据 `model` 名称查询 `chat_model` 表，获取供应商配置
3. 通过 `ChatServiceFactory` 路由到对应的 `IChatService` 实现
4. 包装 `SseEmitter` 为 `BridgeSseEmitter`，统一解析 SSE 数据并回调 `LlmStreamListener`
5. 同步调用 `invoke()` 内部使用 `BlockingStreamListener` 阻塞等待流式结果

---

## 3. 业务模块接入步骤

### 步骤1：注入网关服务

```java
@Resource
private ILlmGatewayService llmGatewayService;
```

### 步骤2：组装 ChatRequest

`ChatRequest` 完整字段说明：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `model` | `String` | 是 | 模型名称，对应 `chat_model.model_name` |
| `messages` | `List<Message>` | 是 | 对话消息列表，至少一条 |
| `prompt` | `String` | 否 | 提示词（辅助字段） |
| `sysPrompt` | `String` | 否 | 系统提示词 |
| `stream` | `Boolean` | 否 | 是否流式，默认 `true` |
| `kid` | `String` | 否 | 知识库ID（RAG 场景用） |
| `userId` | `Long` | 否 | 用户ID |
| `sessionId` | `Long` | 否 | 会话ID |
| `appId` | `String` | 否 | 应用ID |
| `enableThinking` | `Boolean` | 否 | 是否启用深度思考 |
| `autoSelectModel` | `Boolean` | 否 | 是否自动切换模型（失败重试） |
| `tools` | `List<Tools>` | 否 | 可用工具列表（Function Calling） |
| `toolChoice` | `String` | 否 | 工具调用策略：`auto` / `none` / `required` |
| `toolCallId` | `String` | 否 | 工具执行结果回传时的 tool_call_id |

`Message` 构造方式：

```java
// 用户消息
Message.builder().role(Message.Role.USER).content("你好").build();

// 系统消息
Message.builder().role(Message.Role.SYSTEM).content("你是一个助手").build();

// 助手消息
Message.builder().role(Message.Role.ASSISTANT).content("你好！").build();

// 工具调用结果回传
Message.builder().role(Message.Role.TOOL).toolCallId("call_001").content("{\"result\":\"...\"}").build();
```

`Message.Role` 枚举值：

| 枚举 | 值 | 说明 |
|------|------|------|
| `SYSTEM` | `system` | 系统指令 |
| `USER` | `user` | 用户消息 |
| `ASSISTANT` | `assistant` | 模型回复 |
| `FUNCTION` | `function` | 函数返回（已废弃，用 TOOL） |
| `TOOL` | `tool` | 工具执行结果 |

### 步骤3A：同步调用（最常用）

```java
ChatRequest req = new ChatRequest();
req.setModel("siliconflow-deepseek-chat");
req.setMessages(Collections.singletonList(
    Message.builder().role(Message.Role.USER).content("请介绍一下硅基流动").build()
));

String result = llmGatewayService.invoke(req, 120000L);
System.out.println(result);
```

### 步骤3B：流式调用

```java
ChatRequest req = new ChatRequest();
req.setModel("siliconflow-deepseek-chat");
req.setStream(true);
req.setMessages(Collections.singletonList(
    Message.builder().role(Message.Role.USER).content("请介绍一下硅基流动").build()
));

llmGatewayService.stream(req, new LlmStreamListener() {
    @Override
    public void onStart(String modelName, String category) {
        System.out.println("开始调用: " + modelName + " (" + category + ")");
    }

    @Override
    public void onChunk(String chunk) {
        System.out.print(chunk);  // 逐字输出
    }

    @Override
    public void onComplete(String fullText) {
        System.out.println("\n完成，总长度: " + fullText.length());
    }

    @Override
    public void onError(String errorMessage, Throwable throwable) {
        System.err.println("错误: " + errorMessage);
    }
});
```

### 步骤3C：带系统提示词调用

```java
ChatRequest req = new ChatRequest();
req.setModel("siliconflow-deepseek-chat");
req.setMessages(List.of(
    Message.builder().role(Message.Role.SYSTEM).content("你是一个专业的Java开发助手，回答要简洁").build(),
    Message.builder().role(Message.Role.USER).content("Spring Boot 怎么配置跨域？").build()
));

String result = llmGatewayService.invoke(req);
```

---

## 4. 硅基流动配置要求

### 4.1 数据库配置

在 `chat_model` 表新增/维护模型配置：

| 字段 | 值 | 说明 |
|------|------|------|
| `category` | `siliconflow` | 固定值，路由依据 |
| `model_name` | 如 `deepseek-ai/DeepSeek-V3` | 硅基流动 API 的模型名 |
| `api_host` | `https://api.siliconflow.cn/v1/chat/completions` | OpenAI 兼容地址 |
| `api_key` | `sk-xxx` | 你的密钥 |
| `priority` | `10` | 优先级（可选，值越大优先级越高） |

### 4.2 ChatModelVo 字段说明

配置加载后映射为 `ChatModelVo`：

```java
public class ChatModelVo {
    private Long id;              // 主键
    private String category;      // 模型分类（siliconflow）
    private String modelName;     // 模型名称
    private String modelDescribe; // 模型描述
    private Double modelPrice;    // 模型价格
    private String modelType;     // 计费类型
    private String modelShow;     // 是否显示
    private Integer dimension;    // 向量维度（Embedding 模型用）
    private String systemPrompt;  // 系统提示词
    private String apiHost;       // 请求地址
    private String apiKey;        // 密钥
    private Integer priority;     // 优先级
}
```

### 4.3 ChatModeType 分类枚举

```java
public enum ChatModeType {
    OLLAMA("ollama", "本地部署模型"),
    CHAT("chat", "中转模型"),
    DIFY("dify", "Dify"),
    COZE("coze", "扣子"),
    ZHIPU("zhipu", "智谱清言"),
    DEEPSEEK("deepseek", "深度求索"),
    QIANWEN("qianwen", "通义千问"),
    SILICONFLOW("siliconflow", "硅基流动"),
    VECTOR("vector", "知识库向量模型"),
    IMAGE("image", "图片识别模型"),
    FASTGPT("fastgpt", "FastGPT");
}
```

---

## 5. 实现

### 需要实现的场景

- 新接一个当前系统不支持的新供应商协议
- 该供应商不兼容 OpenAI 调用方式，需要单独适配

### 实现步骤

1. 在 `ChatModeType` 枚举中新增分类
2. 实现 `IChatService` 接口
3. 在实现类上加 `@Service`，`getCategory()` 返回新分类值
4. `ChatServiceFactory` 会自动扫描注册

参考实现：
- `SiliconFlowChatServiceImpl.java`（OpenAI 兼容协议）
- `DifyServiceImpl.java`（第三方 API 协议）
- `OllamaServiceImpl.java`（本地部署模型）

---

## 6. RAG 检索增强生成

### 6.1 整体架构

```
用户提问
  ↓
ISearchService.search(query, kid, topK, threshold)
  ↓
┌─────────────────────────────────────────┐
│  优先：VectorStoreService.getQueryVector │  ← 向量检索（Milvus/ES/pgvector）
│  降级：本地关键词匹配                     │  ← 模糊匹配 knowledge_fragment 表
└─────────────────────────────────────────┘
  ↓
List<DocumentChunk> 检索结果
  ↓
RagPromptBuilder.buildRagRequest(model, query, chunks, sysPrompt)
  ↓
组装 ChatRequest = System(参考资料上下文) + User(用户问题)
  ↓
ILlmGatewayService.invoke(chatRequest)
  ↓
模型基于检索上下文生成回答
```

### 6.2 涉及文件清单

| 文件 | 路径 | 说明 |
|------|------|------|
| `DocumentChunk` | `ruoyi-modules-api/ruoyi-chat-api/.../domain/vo/DocumentChunk.java` | 检索结果 VO |
| `ISearchService` | `ruoyi-modules-api/ruoyi-chat-api/.../service/ISearchService.java` | 检索接口 |
| `SearchServiceImpl` | `ruoyi-modules/ruoyi-chat/.../service/rag/SearchServiceImpl.java` | 检索实现 |
| `RagPromptBuilder` | `ruoyi-modules/ruoyi-chat/.../service/rag/RagPromptBuilder.java` | Prompt 组装 |
| `IRagQaService` | `ruoyi-modules-api/ruoyi-chat-api/.../service/IRagQaService.java` | RAG 问答接口 |
| `RagQaServiceImpl` | `ruoyi-modules/ruoyi-chat/.../service/rag/RagQaServiceImpl.java` | RAG 问答实现 |

### 6.3 DocumentChunk 实体

```java
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DocumentChunk {
    private String docId;               // 来源文档ID
    private String fid;                 // 知识片段ID
    private String content;             // 片段原文
    private double score;               // 相似度分数（0~1）
    private Map<String, String> metadata; // 附加元数据
}
```

### 6.4 ISearchService 接口

```java
public interface ISearchService {
    /**
     * 根据查询文本检索相关文档片段
     * @param query           用户原始问题
     * @param kid             知识库ID
     * @param topK            返回条数
     * @param scoreThreshold  最低相似度阈值
     * @return 命中的文档片段列表
     */
    List<DocumentChunk> search(String query, String kid, int topK, double scoreThreshold);
}
```

### 6.5 SearchServiceImpl 实现逻辑

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements ISearchService {

    private final VectorStoreService vectorStoreService;
    private final KnowledgeFragmentMapper fragmentMapper;
    private final KnowledgeInfoMapper knowledgeInfoMapper;
    private final IChatModelService chatModelService;

    @Override
    public List<DocumentChunk> search(String query, String kid, int topK, double scoreThreshold) {
        // 1. 查询知识库配置
        KnowledgeInfo knowledgeInfo = knowledgeInfoMapper.selectOne(
                Wrappers.<KnowledgeInfo>lambdaQuery().eq(KnowledgeInfo::getKid, kid));

        // 2. 获取向量模型配置
        ChatModelVo embeddingModel = getEmbeddingModel(knowledgeInfo.getEmbeddingModelName());
        if (embeddingModel == null) {
            // 降级为本地关键词检索
            return localSearch(query, kid, topK);
        }

        // 3. 向量检索
        QueryVectorBo queryBo = new QueryVectorBo();
        queryBo.setQuery(query);
        queryBo.setKid(kid);
        queryBo.setMaxResults(topK);
        queryBo.setVectorModelName(knowledgeInfo.getVectorModelName());
        queryBo.setEmbeddingModelName(knowledgeInfo.getEmbeddingModelName());
        queryBo.setApiKey(embeddingModel.getApiKey());
        queryBo.setBaseUrl(embeddingModel.getApiHost());

        List<String> matchedContents = vectorStoreService.getQueryVector(queryBo);

        // 4. 反查知识片段元信息，封装为 DocumentChunk
        // ...（通过 content 匹配 KnowledgeFragment 获取 docId、fid）

        return chunks;
    }

    private List<DocumentChunk> localSearch(String query, String kid, int topK) {
        // 本地关键词匹配降级方案
        // 查询 knowledge_fragment 表，用关键词匹配评分排序
    }
}
```

**检索流程说明：**

1. 根据 `kid` 查询 `knowledge_info` 表获取知识库配置（向量模型名、Embedding 模型名）
2. 通过 `chatModelService` 获取 Embedding 模型的 `apiHost` 和 `apiKey`
3. 调用 `VectorStoreService.getQueryVector()` 执行向量检索，返回匹配的文本内容列表
4. 通过内容反查 `knowledge_fragment` 表获取 `docId`、`fid` 等元信息
5. 向量检索失败时，降级为本地关键词匹配（查 `knowledge_fragment` 表，用字符串包含关系评分）

### 6.6 RagPromptBuilder 组装逻辑

```java
public class RagPromptBuilder {

    private static final String DEFAULT_RAG_SYSTEM_TEMPLATE = """
        你是一个知识问答助手。请严格根据以下参考资料回答用户问题。
        如果参考资料中没有相关信息，请明确告知用户"根据现有资料无法回答"，不要编造。

        ===参考资料开始===
        %s
        ===参考资料结束===
        """;

    public static ChatRequest buildRagRequest(String model, String userQuery,
                                               List<DocumentChunk> chunks, String sysPrompt) {
        // 1. 将 chunks 格式化为上下文文本
        String context = formatChunks(chunks);

        // 2. 拼接系统提示词
        String systemPrompt = (sysPrompt != null && !sysPrompt.isBlank())
                ? sysPrompt + "\n\n===参考资料===\n" + context + "\n===参考资料结束==="
                : String.format(DEFAULT_RAG_SYSTEM_TEMPLATE, context);

        // 3. 构建 ChatRequest
        List<Message> messages = new ArrayList<>();
        messages.add(Message.builder().role(Message.Role.SYSTEM).content(systemPrompt).build());
        messages.add(Message.builder().role(Message.Role.USER).content(userQuery).build());

        ChatRequest req = new ChatRequest();
        req.setModel(model);
        req.setMessages(messages);
        req.setPrompt(userQuery);
        req.setStream(true);
        return req;
    }

    private static String formatChunks(List<DocumentChunk> chunks) {
        // 输出格式：
        // 【片段1】(来源: doc_xxx, 相关度: 0.95)
        // <片段内容>
        //
        // 【片段2】(来源: doc_yyy, 相关度: 0.87)
        // <片段内容>
    }
}
```

### 6.7 IRagQaService 接口

```java
public interface IRagQaService {
    /**
     * 基于知识库的 RAG 问答
     * @param question 用户问题
     * @param kid      知识库ID
     * @param model    模型名称
     * @return 模型生成的回答
     */
    String answer(String question, String kid, String model);
}
```

### 6.8 RagQaServiceImpl 实现

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class RagQaServiceImpl implements IRagQaService {

    private final ILlmGatewayService llmGatewayService;
    private final ISearchService searchService;

    private static final int DEFAULT_TOP_K = 5;
    private static final double DEFAULT_SCORE_THRESHOLD = 0.5;

    @Override
    public String answer(String question, String kid, String model) {
        // 1. 向量检索相关文档片段
        List<DocumentChunk> chunks = searchService.search(
                question, kid, DEFAULT_TOP_K, DEFAULT_SCORE_THRESHOLD);
        log.info("RAG 检索完成: kid={}, 命中片段数={}", kid, chunks.size());

        // 2. 组装 RAG Prompt
        ChatRequest req = RagPromptBuilder.buildRagRequest(model, question, chunks, null);

        // 3. 调用模型生成回答
        return llmGatewayService.invoke(req, 120000L);
    }
}
```

### 6.9 业务调用示例

```java
@RestController
@RequestMapping("/api/rag")
public class RagController {

    @Resource
    private IRagQaService ragQaService;

    @GetMapping("/ask")
    public String ask(@RequestParam String question,
                      @RequestParam String kid,
                      @RequestParam(defaultValue = "siliconflow-deepseek-chat") String model) {
        return ragQaService.answer(question, kid, model);
    }
}
```

### 6.10 向量存储选型

项目通过 `VectorStoreStrategyFactory` 策略模式支持多种向量存储后端：

| 方案 | 适用场景 | 对接方式 |
|------|---------|---------|
| Milvus | 大规模向量检索（百万级以上） | Milvus Java SDK |
| Elasticsearch KNN | 已有 ES 集群，数据量中等 | RestHighLevelClient |
| PostgreSQL pgvector | 轻量级，不想引入额外中间件 | JDBC + pgvector 扩展 |

### 6.11 知识库数据模型

```
knowledge_info（知识库）
  ├── kid (知识库唯一标识)
  ├── kname (知识库名称)
  ├── embeddingModelName (向量化模型名称)
  ├── vectorModelName (向量库模型名称)
  ├── retrieveLimit (检索条数)
  └── textBlockSize (文本块大小)

knowledge_attach（知识附件）
  ├── kid (关联知识库)
  ├── docId (文档唯一标识)
  └── docName / docType (文件名/类型)

knowledge_fragment（知识片段）
  ├── kid (关联知识库)
  ├── docId (关联文档)
  ├── fid (片段唯一标识)
  ├── idx (片段索引)
  └── content (片段原文)
```

---

## 7. 工具调用（Function Calling）

### 7.1 概述

工具调用允许模型在对话中决定是否需要调用外部函数（如查数据库、调接口、查天气等），并将执行结果回传给模型继续生成最终回答。

```
用户提问 + 工具定义
  ↓
ILlmGatewayService.invoke()
  ↓
模型判断：需要工具？ ──否──→ 直接返回回答
  │
  是
  ↓
返回 tool_calls（函数名 + 参数）
  ↓
ToolCallServiceImpl 并行执行所有工具函数
  ↓
将执行结果作为 TOOL 消息回传
  ↓
ILlmGatewayService.invoke()（第二轮）
  ↓
模型基于工具结果生成最终回答
```

### 7.2 涉及文件清单

| 文件 | 路径 | 说明 |
|------|------|------|
| `ChatRequest` | `ruoyi-common/ruoyi-common-chat/.../request/ChatRequest.java` | 新增 tools/toolChoice/toolCallId 字段 |
| `Tools` | `ruoyi-common/ruoyi-common-chat/.../entity/chat/tool/Tools.java` | 工具定义（已有） |
| `ToolsFunction` | `ruoyi-common/ruoyi-common-chat/.../entity/chat/tool/ToolsFunction.java` | 函数定义（已有） |
| `ToolCalls` | `ruoyi-common/ruoyi-common-chat/.../entity/chat/tool/ToolCalls.java` | 模型返回的工具调用（已有） |
| `ToolCallFunction` | `ruoyi-common/ruoyi-common-chat/.../entity/chat/tool/ToolCallFunction.java` | 调用的函数信息（已有） |
| `ToolCallRequest` | `ruoyi-modules-api/ruoyi-chat-api/.../domain/vo/ToolCallRequest.java` | 工具调用请求 VO（新增） |
| `IToolCallService` | `ruoyi-modules-api/ruoyi-chat-api/.../service/IToolCallService.java` | 工具调用接口（新增） |
| `ToolCallServiceImpl` | `ruoyi-modules/ruoyi-chat/.../service/tool/ToolCallServiceImpl.java` | 工具调用实现（新增） |
| `SiliconFlowChatServiceImpl` | `ruoyi-modules/ruoyi-chat/.../chat/impl/SiliconFlowChatServiceImpl.java` | 支持 tools 透传（已修改） |

### 7.3 工具定义结构（已有类）

项目已有完整的工具定义类体系，位于 `org.ruoyi.common.chat.entity.chat.tool` 包下：

```java
// 工具包装
@Data @Builder
public class Tools {
    private String type;              // 固定 "function"
    private ToolsFunction function;
}

// 函数定义
@Data @Builder
public class ToolsFunction {
    private String name;              // 函数名，如 "queryOrderStatus"
    private String description;       // 函数描述，给模型理解用
    private Parameters parameters;    // JSON Schema 格式的参数定义
}

// 参数定义
@Data @Builder
public class Parameters {
    private String type;              // 固定 "object"
    private Object properties;        // 参数属性描述（Map 结构）
    private List<String> required;    // 必填参数列表
}
```

### 7.4 ChatRequest 工具相关字段（已新增）

```java
public class ChatRequest {
    // ... 已有字段 ...

    /** 可用工具列表（Function Calling） */
    private List<Tools> tools;

    /** 工具调用策略：auto / none / required */
    private String toolChoice;

    /** 工具执行结果回传时对应的 tool_call_id */
    private String toolCallId;
}
```

### 7.5 IToolCallService 接口

```java
public interface IToolCallService {

    /**
     * 带工具调用的对话（自动处理工具调用循环）
     * @param model         模型名称
     * @param userMessage   用户消息
     * @param tools         可用工具列表
     * @param toolFunctions 工具名 → 执行函数的映射
     * @return 最终回答文本
     */
    String chatWithTools(String model, String userMessage,
                         List<Tools> tools,
                         Map<String, Function<String, String>> toolFunctions);

    /**
     * 带工具调用的对话（带系统提示词）
     */
    String chatWithTools(String model, String systemPrompt, String userMessage,
                         List<Tools> tools,
                         Map<String, Function<String, String>> toolFunctions);

    /**
     * 解析模型返回中的工具调用请求
     * @param response 模型原始返回
     * @return 工具调用列表，如果没有工具调用则返回空列表
     */
    List<ToolCallRequest> parseToolCalls(String response);
}
```

### 7.6 ToolCallRequest 实体

```java
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ToolCallRequest {
    private String id;            // 工具调用ID（如 "call_001"）
    private String functionName;  // 要调用的函数名
    private String arguments;     // 函数参数（JSON 字符串）
}
```

### 7.7 ToolCallServiceImpl 实现逻辑

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class ToolCallServiceImpl implements IToolCallService {

    private final ILlmGatewayService llmGatewayService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String chatWithTools(String model, String systemPrompt, String userMessage,
                                List<Tools> tools,
                                Map<String, Function<String, String>> toolFunctions) {
        // ====== 第一轮：带工具定义调用模型 ======
        List<Message> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            messages.add(Message.builder()
                    .role(Message.Role.SYSTEM).content(systemPrompt).build());
        }
        messages.add(Message.builder()
                .role(Message.Role.USER).content(userMessage).build());

        ChatRequest req = new ChatRequest();
        req.setModel(model);
        req.setMessages(messages);
        req.setTools(tools);          // 传入工具定义
        req.setToolChoice("auto");    // 让模型自动决定是否调用工具
        req.setStream(false);

        String firstResponse = llmGatewayService.invoke(req, 60000L);

        // ====== 解析工具调用 ======
        List<ToolCallRequest> toolCalls = parseToolCalls(firstResponse);
        if (toolCalls.isEmpty()) {
            return firstResponse;  // 模型直接回答，无需工具
        }

        // ====== 并行执行所有工具 ======
        Map<String, String> toolResults = executeToolCalls(toolCalls, toolFunctions);

        // ====== 第二轮：回传工具结果 ======
        List<Message> followUpMessages = new ArrayList<>(messages);

        // 添加助手的工具调用消息
        List<ToolCalls> assistantToolCalls = new ArrayList<>();
        for (ToolCallRequest tcr : toolCalls) {
            assistantToolCalls.add(ToolCalls.builder()
                    .id(tcr.getId())
                    .type("function")
                    .function(ToolCallFunction.builder()
                            .name(tcr.getFunctionName())
                            .arguments(tcr.getArguments())
                            .build())
                    .build());
        }
        followUpMessages.add(Message.builder()
                .role(Message.Role.ASSISTANT)
                .toolCalls(assistantToolCalls)
                .build());

        // 添加每个工具的执行结果
        for (ToolCallRequest tcr : toolCalls) {
            followUpMessages.add(Message.builder()
                    .role(Message.Role.TOOL)
                    .toolCallId(tcr.getId())
                    .content(toolResults.getOrDefault(tcr.getId(), "{}"))
                    .build());
        }

        ChatRequest followUpReq = new ChatRequest();
        followUpReq.setModel(model);
        followUpReq.setMessages(followUpMessages);
        followUpReq.setStream(false);

        return llmGatewayService.invoke(followUpReq, 120000L);
    }

    @Override
    public List<ToolCallRequest> parseToolCalls(String response) {
        // 解析 JSON 响应中的 choices[0].message.tool_calls 数组
        // 非 JSON 或无 tool_calls 字段 → 返回空列表（模型直接回答）
    }

    private Map<String, String> executeToolCalls(List<ToolCallRequest> toolCalls,
                                                  Map<String, Function<String, String>> toolFunctions) {
        // 使用 CompletableFuture 并行执行所有工具函数
        // 工具不存在时返回 {"error":"tool not found: xxx"}
        // 工具执行异常时返回 {"error":"错误信息"}
    }
}
```

### 7.8 工具调用请求/响应格式

**请求格式**（发给模型的 tools 字段）：

```json
{
  "model": "deepseek-ai/DeepSeek-V3",
  "messages": [
    {"role": "user", "content": "帮我查一下订单 A001 的状态"}
  ],
  "tools": [
    {
      "type": "function",
      "function": {
        "name": "queryOrderStatus",
        "description": "根据订单编号查询订单当前状态和物流信息",
        "parameters": {
          "type": "object",
          "properties": {
            "orderId": {
              "type": "string",
              "description": "订单编号"
            }
          },
          "required": ["orderId"]
        }
      }
    }
  ],
  "tool_choice": "auto"
}
```

**模型返回工具调用**：

```json
{
  "choices": [{
    "message": {
      "role": "assistant",
      "content": null,
      "tool_calls": [
        {
          "id": "call_abc123",
          "type": "function",
          "function": {
            "name": "queryOrderStatus",
            "arguments": "{\"orderId\":\"A001\"}"
          }
        }
      ]
    }
  }]
}
```

**回传工具执行结果**：

```json
{
  "messages": [
    {"role": "user", "content": "帮我查一下订单 A001 的状态"},
    {"role": "assistant", "tool_calls": [
      {"id": "call_abc123", "type": "function", "function": {"name": "queryOrderStatus", "arguments": "{\"orderId\":\"A001\"}"}}
    ]},
    {"role": "tool", "tool_call_id": "call_abc123", "content": "{\"orderId\":\"A001\",\"status\":\"已发货\",\"tracking\":\"SF1234567890\"}"}
  ]
}
```

### 7.9 业务调用示例

```java
@Service
public class OrderService {

    @Resource
    private IToolCallService toolCallService;

    public String chat(String userMessage) {
        // 1. 定义工具
        Map<String, Object> params = Map.of(
                "type", "object",
                "properties", Map.of(
                        "orderId", Map.of("type", "string", "description", "订单编号")
                ),
                "required", List.of("orderId")
        );

        Tools tool = Tools.builder()
                .type("function")
                .function(ToolsFunction.builder()
                        .name("queryOrderStatus")
                        .description("根据订单编号查询订单状态和物流信息")
                        .parameters(Parameters.builder()
                                .type("object")
                                .properties(params)
                                .required(List.of("orderId"))
                                .build())
                        .build())
                .build();

        // 2. 定义工具执行函数
        Map<String, Function<String, String>> toolFunctions = new HashMap<>();
        toolFunctions.put("queryOrderStatus", arguments -> {
            // 解析参数，执行业务逻辑
            String orderId = /* 从 arguments JSON 中解析 */;
            return queryOrderFromDb(orderId);  // 返回 JSON 字符串
        });

        // 3. 一行代码完成工具调用全流程
        return toolCallService.chatWithTools(
                "siliconflow-deepseek-chat",
                "你是一个订单查询助手",
                userMessage,
                List.of(tool),
                toolFunctions
        );
    }
}
```

### 7.10 多工具并行调用

模型可能在一次响应中请求调用多个工具，`ToolCallServiceImpl` 使用 `CompletableFuture` 并行执行：

```java
// 模型可能同时返回多个 tool_calls：
// [
//   { "id": "call_001", "function": { "name": "queryOrderStatus", "arguments": "{\"orderId\":\"A001\"}" } },
//   { "id": "call_002", "function": { "name": "queryUserInfo",   "arguments": "{\"userId\":\"U001\"}" } }
// ]

// ToolCallServiceImpl 内部自动并行执行：
CompletableFuture<Void> future1 = CompletableFuture.runAsync(() -> {
    results.put("call_001", toolFunctions.get("queryOrderStatus").apply(args1));
});
CompletableFuture<Void> future2 = CompletableFuture.runAsync(() -> {
    results.put("call_002", toolFunctions.get("queryUserInfo").apply(args2));
});
CompletableFuture.allOf(future1, future2).join();
```

### 7.11 SiliconFlowChatServiceImpl 工具透传（已修改）

修改后的 `chat` 方法支持将 `ChatRequest` 中的 `tools` 和 `toolChoice` 透传到 `ChatCompletion`：

```java
@Override
public SseEmitter chat(ChatRequest chatRequest, SseEmitter emitter) {
    ChatModelVo chatModelVo = chatModelService.selectModelByName(chatRequest.getModel());
    OpenAiStreamClient client = ChatConfig.createOpenAiStreamClient(
            chatModelVo.getApiHost(), chatModelVo.getApiKey());

    ChatCompletion.ChatCompletionBuilder<?, ?> builder = ChatCompletion
        .builder()
        .messages(chatRequest.getMessages())
        .model(chatRequest.getModel())
        .stream(true);

    // 工具调用支持
    if (chatRequest.getTools() != null && !chatRequest.getTools().isEmpty()) {
        builder.tools(chatRequest.getTools());
    }
    if (chatRequest.getToolChoice() != null) {
        builder.toolChoice(chatRequest.getToolChoice());
    }

    ChatCompletion completion = builder.build();
    SSEEventSourceListener listener = ChatServiceHelper.createOpenAiListener(emitter, chatRequest);
    client.streamChatCompletion(completion, listener);
    return emitter;
}
```

`ChatCompletion` 继承自 `BaseChatCompletion`，后者已有 `tools` 和 `toolChoice` 字段：

```java
public class BaseChatCompletion {
    private List<Tools> tools;        // 工具列表
    private Object toolChoice;        // 工具策略
    // ... 其他字段
}
```

### 7.12 常用工具定义参考

| 工具名 | 描述 | 典型参数 |
|--------|------|---------|
| `queryOrderStatus` | 查询订单状态与物流 | orderId |
| `searchKnowledge` | 检索知识库文档（内部 RAG） | query, topK |
| `executeSql` | 执行只读 SQL 查询 | sql |
| `sendNotification` | 发送消息通知 | userId, channel, content |
| `getWeather` | 查询指定城市天气 | city, date |
| `getUserInfo` | 查询用户信息 | userId |

---

## 8. 现有相关实现

### 8.1 核心框架

| 类 | 路径 | 说明 |
|---|------|------|
| `ILlmGatewayService` | `ruoyi-modules-api/ruoyi-chat-api/.../service/` | 统一调用接口 |
| `LlmStreamListener` | `ruoyi-modules-api/ruoyi-chat-api/.../service/` | 流式监听器 |
| `LlmGatewayServiceImpl` | `ruoyi-modules/ruoyi-chat/.../impl/` | 网关实现（路由+SSE桥接） |
| `ChatServiceFactory` | `ruoyi-modules/ruoyi-chat/.../factory/` | 服务工厂（按 category 路由） |
| `IChatService` | `ruoyi-modules/ruoyi-chat/.../chat/` | 供应商实现接口 |
| `ChatRequest` | `ruoyi-common/ruoyi-common-chat/.../request/` | 统一请求对象 |
| `ChatCompletion` | `ruoyi-common/ruoyi-common-chat/.../entity/chat/` | OpenAI 协议请求体 |
| `Message` | `ruoyi-common/ruoyi-common-chat/.../entity/chat/` | 消息实体 |

### 8.2 硅基流动实现

| 类 | 说明 |
|---|------|
| `SiliconFlowChatServiceImpl` | `siliconflow` 分类的 IChatService 实现 |
| `ChatModeType.SILICONFLOW` | 分类枚举值 `"siliconflow"` |

### 8.3 RAG 实现（新增）

| 类 | 说明 |
|---|------|
| `DocumentChunk` | 检索结果 VO |
| `ISearchService` | 向量检索接口 |
| `SearchServiceImpl` | 检索实现（向量检索 + 本地降级） |
| `RagPromptBuilder` | RAG Prompt 组装工具 |
| `IRagQaService` | RAG 问答接口 |
| `RagQaServiceImpl` | RAG 问答实现 |

### 8.4 工具调用实现（新增）

| 类 | 说明 |
|---|------|
| `ToolCallRequest` | 工具调用请求 VO |
| `IToolCallService` | 工具调用接口 |
| `ToolCallServiceImpl` | 工具调用实现（自动循环 + 并行执行） |

### 8.5 工具调用基础类（已有）

| 类 | 说明 |
|---|------|
| `Tools` | 工具定义包装 |
| `ToolsFunction` | 函数定义（name + description + parameters） |
| `Parameters` | 参数定义（JSON Schema） |
| `ToolCalls` | 模型返回的工具调用 |
| `ToolCallFunction` | 调用的函数信息 |
| `ToolChoice` | 工具选择策略枚举 |

---

## 9. 常见问题

| 现象 | 原因 | 解决方案 |
|------|------|---------|
| 报 "model not found" | `chat_model.model_name` 和请求 `model` 不一致 | 检查数据库配置，确保名称完全匹配 |
| 报路由不支持 | `chat_model.category` 没填 `siliconflow` | 检查 category 字段值 |
| 报 401/403 | `api_key` 无效或过期 | 重新生成密钥 |
| 报连接失败 | `api_host` 不可达 | 检查网络和地址格式 |
| RAG 检索无结果 | 知识库未上传文档或向量化失败 | 检查 knowledge_fragment 表是否有数据 |
| RAG 检索降级为本地 | 向量模型配置有误或向量库不可用 | 检查 embeddingModelName 和 vectorModelName 配置 |
| 工具调用不生效 | 模型不支持 Function Calling | 确认使用的模型支持工具调用（如 DeepSeek-V3） |
| 工具执行返回 error | 工具函数实现异常 | 检查 toolFunctions 映射中的函数实现 |
| 工具调用后模型回答为空 | tool_calls 解析失败 | 检查模型返回格式是否符合 OpenAI 协议 |
