package org.ruoyi.common.chat.deepseek;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.entity.chat.ChatChoice;
import org.ruoyi.common.chat.entity.chat.ChatCompletion;
import org.ruoyi.common.chat.entity.chat.ChatCompletionResponse;
import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.openai.OpenAiClient;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * DeepSeek统一客户端（教学模块共用）。
 * <p>API Key解析链：edu.ai.api-key → teaching.qa.deepseek-api-key → 环境变量 DEEPSEEK_API_KEY。</p>
 */
@Slf4j
@Component
public class DeepSeekClient {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final String apiKey;
    private final String apiHost;
    private final String model;

    public DeepSeekClient(@Value("${edu.ai.api-key:}") String eduKey,
                          @Value("${teaching.qa.deepseek-api-key:}") String teachingKey,
                          @Value("${edu.ai.api-host:https://api.deepseek.com/}") String apiHost,
                          @Value("${edu.ai.model:deepseek-chat}") String model) {
        String key = StringUtils.isNotBlank(eduKey) ? eduKey : teachingKey;
        if (StringUtils.isBlank(key)) {
            key = System.getenv("DEEPSEEK_API_KEY");
        }
        this.apiKey = key;
        this.apiHost = normalizeHost(apiHost);
        this.model = StringUtils.isNotBlank(model) ? model : "deepseek-chat";
    }

    /**
     * 是否已配置可用Key（未配置时调用方可选择降级策略）
     */
    public boolean isConfigured() {
        return StringUtils.isNotBlank(apiKey);
    }

    /**
     * 单轮对话
     */
    public String chat(String systemPrompt, String userMessage) {
        return chat(systemPrompt, userMessage, 0.3);
    }

    /**
     * 单轮对话（自定义温度）
     */
    public String chat(String systemPrompt, String userMessage, double temperature) {
        List<Message> messages = new ArrayList<>();
        if (StringUtils.isNotBlank(systemPrompt)) {
            messages.add(Message.builder().role(Message.Role.SYSTEM).content(systemPrompt).build());
        }
        messages.add(Message.builder().role(Message.Role.USER).content(userMessage).build());
        return doChat(messages, temperature);
    }

    /**
     * 要求模型返回严格JSON并解析为对象。失败自动重试一次（附加更强约束），仍失败抛ServiceException。
     */
    public <T> T chatJson(String systemPrompt, String userPrompt, TypeReference<T> type) {
        String json = chatJsonText(systemPrompt, userPrompt);
        try {
            return OBJECT_MAPPER.readValue(json, type);
        } catch (Exception e) {
            log.warn("DeepSeek JSON解析失败，重试一次。原始返回: {}", StringUtils.substring(json, 0, 200));
        }
        json = chatJsonText(systemPrompt, userPrompt + "\n\n再次强调：只输出合法的JSON，不要任何解释、注释或markdown代码块。");
        try {
            return OBJECT_MAPPER.readValue(json, type);
        } catch (Exception e) {
            throw new ServiceException("AI返回数据解析失败，请稍后重试");
        }
    }

    /**
     * 要求模型返回严格JSON，返回提取后的JSON文本（含一次自愈重试）
     */
    public String chatJsonText(String systemPrompt, String userPrompt) {
        String strictSystem = (StringUtils.isNotBlank(systemPrompt) ? systemPrompt + "\n" : "")
            + "输出要求：只返回合法的JSON，不要包含markdown代码块标记或任何额外解释。";
        return chat(strictSystem, userPrompt, 0.1);
    }

    private String doChat(List<Message> messages, double temperature) {
        requireKey();
        OpenAiClient client = OpenAiClient.builder()
            .apiHost(apiHost)
            .apiKey(Collections.singletonList(apiKey))
            .build();
        ChatCompletion completion = ChatCompletion.builder()
            .model(model)
            .temperature(temperature)
            .messages(messages)
            .build();
        try {
            ChatCompletionResponse response = client.chatCompletion(completion);
            if (response == null || CollUtil.isEmpty(response.getChoices())) {
                throw new ServiceException("AI服务未返回结果，请稍后重试");
            }
            ChatChoice first = response.getChoices().get(0);
            if (first.getMessage() == null || first.getMessage().getContent() == null) {
                throw new ServiceException("AI服务未返回内容，请稍后重试");
            }
            return String.valueOf(first.getMessage().getContent());
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("DeepSeek调用失败: {}", e.getMessage());
            throw new ServiceException("AI服务调用失败: " + e.getMessage());
        }
    }

    private void requireKey() {
        if (StringUtils.isBlank(apiKey)) {
            throw new ServiceException("未配置DeepSeek API Key，请设置环境变量 DEEPSEEK_API_KEY 或配置 edu.ai.api-key");
        }
    }

    private static String normalizeHost(String host) {
        String value = StringUtils.isBlank(host) ? "https://api.deepseek.com/" : host;
        return value.endsWith("/") ? value : value + "/";
    }
}
