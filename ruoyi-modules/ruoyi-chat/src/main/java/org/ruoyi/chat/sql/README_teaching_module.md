# Teaching Module (知识库管理 + 智能答疑)

本次改动实现了教学管理模块的两个能力：

1. 知识库管理：上传文档并自动切分、向量化入库。
2. 智能答疑：基于知识库检索(RAG) + DeepSeek 生成回答。

## 1. 数据库变更

执行：`teaching_module_menu.sql`

该脚本包含：

- 教学管理菜单与按钮权限。
- 教学问答会话表：`teaching_qa_session`。
- 教学问答消息表：`teaching_qa_message`。

## 2. 配置项

已在 `ruoyi-admin/src/main/resources/application-dev.yml` 增加：

```yaml
teaching:
  qa:
    deepseek-api-host: ${DEEPSEEK_API_HOST:https://api.deepseek.com/}
    deepseek-model: ${DEEPSEEK_MODEL:deepseek-chat}
    deepseek-api-key: ${DEEPSEEK_API_KEY:}
```

推荐使用环境变量：

```powershell
$env:DEEPSEEK_API_HOST="https://api.deepseek.com/"
$env:DEEPSEEK_MODEL="deepseek-chat"
$env:DEEPSEEK_API_KEY="<YOUR_DEEPSEEK_API_KEY>"
```

## 3. 后端接口

- `GET /teaching/knowledge/list`
- `POST /teaching/knowledge/save`
- `POST /teaching/knowledge/remove/{kid}`
- `GET /teaching/knowledge/detail/{kid}`
- `POST /teaching/knowledge/attach/upload`
- `POST /teaching/knowledge/attach/remove/{kid}`
- `GET /teaching/knowledge/fragment/list/{docId}`
- `POST /teaching/qa/ask`
- `POST /teaching/qa/ask/stream`（SSE流式）

### SSE 事件协议

- `[START]`: 开始事件
- `message`: 增量文本（默认 event 为空）
- `[DONE]`: 结束事件，`data` 含 `answer` 与 `references`
- `[ERROR]`: 错误事件

## 4. 前端页面

- `apps/web-antd/src/views/teaching/knowledge-base/index.vue`
- `apps/web-antd/src/views/teaching/qa/index.vue`

> 菜单由数据库 `sys_menu` 驱动，执行 SQL 后即可在前端菜单显示。
