package org.ruoyi.chat.service.chat.impl;

import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.chat.enums.ChatModeType;
import org.ruoyi.chat.listener.SSEEventSourceListener;
import org.ruoyi.chat.service.chat.IChatService;
import org.ruoyi.chat.support.ChatServiceHelper;
import org.ruoyi.chat.config.ChatConfig;
import org.ruoyi.common.chat.entity.chat.ChatCompletion;
import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.openai.OpenAiStreamClient;
import org.ruoyi.common.chat.request.ChatRequest;
import org.ruoyi.domain.vo.ChatModelVo;
import org.ruoyi.service.IChatModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * SiliconFlow（硅基流动）模型服务。
 * SiliconFlow 使用 OpenAI 兼容协议。
 */
@Service
@Slf4j
public class SiliconFlowChatServiceImpl implements IChatService {

    @Autowired
    private IChatModelService chatModelService;

    @Override
    public SseEmitter chat(ChatRequest chatRequest, SseEmitter emitter) {
        ChatModelVo chatModelVo = chatModelService.selectModelByName(chatRequest.getModel());
        OpenAiStreamClient openAiStreamClient = ChatConfig.createOpenAiStreamClient(chatModelVo.getApiHost(), chatModelVo.getApiKey());
        List<Message> messages = chatRequest.getMessages();
        SSEEventSourceListener listener = ChatServiceHelper.createOpenAiListener(emitter, chatRequest);
        ChatCompletion.ChatCompletionBuilder<?, ?> builder = ChatCompletion
            .builder()
            .messages(messages)
            .model(chatRequest.getModel())
            .stream(true);
        if (chatRequest.getTools() != null && !chatRequest.getTools().isEmpty()) {
            builder.tools(chatRequest.getTools());
        }
        if (chatRequest.getToolChoice() != null) {
            builder.toolChoice(chatRequest.getToolChoice());
        }
        ChatCompletion completion = builder.build();
        try {
            openAiStreamClient.streamChatCompletion(completion, listener);
        } catch (Exception ex) {
            ChatServiceHelper.onStreamError(emitter, ex.getMessage());
            throw ex;
        }
        return emitter;
    }

    @Override
    public void chat(ChatRequest request, StreamingChatResponseHandler handler) {
        ChatModelVo chatModelVo = chatModelService.selectModelByName(request.getModel());
        StreamingChatModel model = OpenAiStreamingChatModel.builder()
            .baseUrl(chatModelVo.getApiHost())
            .apiKey(chatModelVo.getApiKey())
            .modelName(chatModelVo.getModelName())
            .temperature(0.7)
            .build();
        model.chat(convertToLangchainRequest(request), handler);
    }

    @Override
    public String getCategory() {
        return ChatModeType.SILICONFLOW.getCode();
    }
}

