package org.ruoyi.education.ai;

import lombok.RequiredArgsConstructor;
import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.deepseek.DeepSeekClient;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * DeepSeek AI 服务适配器（委托统一客户端，Key由 edu.ai/teaching.qa/环境变量 DEEPSEEK_API_KEY 解析）
 */
@Service
@RequiredArgsConstructor
public class ThirdPartyAiServiceAdapter {

    private final DeepSeekClient deepSeekClient;

    /**
     * 调用 DeepSeek API（单轮对话）
     */
    public String chat(String systemPrompt, String userMessage) {
        return deepSeekClient.chat(systemPrompt, userMessage);
    }

    /**
     * 调用 DeepSeek API（多轮对话）
     */
    public String chat(List<Message> messages) {
        StringBuilder sb = new StringBuilder();
        for (Message message : messages) {
            String role = String.valueOf(message.getRole()).toLowerCase();
            sb.append(role).append(": ").append(message.getContent()).append("\n");
        }
        return deepSeekClient.chat("你是一个专业的教学助手。请依据对话内容作出准确、可执行的回答。", sb.toString());
    }
}
