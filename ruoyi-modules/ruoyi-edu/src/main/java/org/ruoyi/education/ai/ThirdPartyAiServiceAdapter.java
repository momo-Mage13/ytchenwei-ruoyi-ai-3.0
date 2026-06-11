package org.ruoyi.education.ai;

import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.entity.chat.ChatCompletion;
import org.ruoyi.common.chat.entity.chat.ChatCompletionResponse;
import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.openai.OpenAiClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * DeepSeek AI 服务适配器
 */
@Slf4j
@Service
public class ThirdPartyAiServiceAdapter {

    private static final String DEEP_SEEK_API_HOST = "https://api.deepseek.com/";
    private static final String DEEP_SEEK_API_KEY = "sk-your-deepseek-api-key";
    private static final String DEEP_SEEK_MODEL = "deepseek-chat";

    /**
     * 调用 DeepSeek API（单轮对话）
     */
    public String chat(String systemPrompt, String userMessage) {
        try {
            OpenAiClient client = new OpenAiClient.Builder()
                    .apiKey(Collections.singletonList(DEEP_SEEK_API_KEY))
                    .apiHost(DEEP_SEEK_API_HOST)
                    .build();

            List<Message> messages = new ArrayList<>();
            if (systemPrompt != null && !systemPrompt.isBlank()) {
                messages.add(Message.builder().role(Message.Role.SYSTEM).content(systemPrompt).build());
            }
            messages.add(Message.builder().role(Message.Role.USER).content(userMessage).build());

            ChatCompletion completion = ChatCompletion.builder()
                    .messages(messages)
                    .model(DEEP_SEEK_MODEL)
                    .build();

            ChatCompletionResponse response = client.chatCompletion(completion);
            if (response != null && response.getChoices() != null && !response.getChoices().isEmpty()) {
                Object content = response.getChoices().get(0).getMessage().getContent();
                return content != null ? content.toString() : "";
            }
            return "";
        } catch (Exception e) {
            log.error("DeepSeek API调用失败", e);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage());
        }
    }

    /**
     * 调用 DeepSeek API（多轮对话）
     */
    public String chat(List<Message> messages) {
        try {
            OpenAiClient client = new OpenAiClient.Builder()
                    .apiKey(Collections.singletonList(DEEP_SEEK_API_KEY))
                    .apiHost(DEEP_SEEK_API_HOST)
                    .build();

            ChatCompletion completion = ChatCompletion.builder()
                    .messages(messages)
                    .model(DEEP_SEEK_MODEL)
                    .build();

            ChatCompletionResponse response = client.chatCompletion(completion);
            if (response != null && response.getChoices() != null && !response.getChoices().isEmpty()) {
                Object content = response.getChoices().get(0).getMessage().getContent();
                return content != null ? content.toString() : "";
            }
            return "";
        } catch (Exception e) {
            log.error("DeepSeek API调用失败", e);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage());
        }
    }
}
