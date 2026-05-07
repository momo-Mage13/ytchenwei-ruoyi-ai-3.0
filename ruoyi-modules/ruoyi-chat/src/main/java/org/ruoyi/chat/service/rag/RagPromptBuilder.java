package org.ruoyi.chat.service.rag;

import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.request.ChatRequest;
import org.ruoyi.domain.vo.DocumentChunk;

import java.util.ArrayList;
import java.util.List;

/**
 * RAG Prompt 组装工具
 */
public class RagPromptBuilder {

    private static final String DEFAULT_RAG_SYSTEM_TEMPLATE = """
            你是一个知识问答助手。请严格根据以下参考资料回答用户问题。
            如果参考资料中没有相关信息，请明确告知用户"根据现有资料无法回答"，不要编造。

            ===参考资料开始===
            %s
            ===参考资料结束===
            """;

    /**
     * 构建带 RAG 上下文的 ChatRequest
     *
     * @param model       模型名称
     * @param userQuery   用户问题
     * @param chunks      检索到的文档片段
     * @param sysPrompt   自定义系统提示词（可选，为空则使用默认模板）
     * @return ChatRequest
     */
    public static ChatRequest buildRagRequest(String model, String userQuery,
                                               List<DocumentChunk> chunks, String sysPrompt) {
        String context = formatChunks(chunks);
        String systemPrompt;
        if (sysPrompt != null && !sysPrompt.isBlank()) {
            systemPrompt = sysPrompt + "\n\n===参考资料===\n" + context + "\n===参考资料结束===";
        } else {
            systemPrompt = String.format(DEFAULT_RAG_SYSTEM_TEMPLATE, context);
        }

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
        if (chunks == null || chunks.isEmpty()) {
            return "（无相关参考资料）";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = chunks.get(i);
            sb.append(String.format("【片段%d】(来源: %s, 相关度: %.2f)\n%s\n\n",
                    i + 1,
                    chunk.getDocId(),
                    chunk.getScore(),
                    chunk.getContent()));
        }
        return sb.toString();
    }
}
