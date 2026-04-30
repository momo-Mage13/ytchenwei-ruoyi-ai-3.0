package org.ruoyi.graph.service.llm.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.request.ChatRequest;
import org.ruoyi.domain.vo.ChatModelVo;
import org.ruoyi.graph.service.llm.IGraphLLMService;
import org.ruoyi.service.ILlmGatewayService;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * DeepSeek 图谱 LLM 服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeepSeekGraphLLMServiceImpl implements IGraphLLMService {

    private static final long GRAPH_LLM_TIMEOUT_MILLIS = 120_000L;

    private final ILlmGatewayService llmGatewayService;

    @Override
    public String extractGraph(String prompt, ChatModelVo chatModel) {
        log.info("DeepSeek graph invoke: model={}, category={}, promptLength={}",
            chatModel.getModelName(), chatModel.getCategory(), prompt.length());

        ChatRequest request = buildRequest(prompt, chatModel.getModelName());
        String responseText = llmGatewayService.invoke(request, GRAPH_LLM_TIMEOUT_MILLIS);

        log.info("DeepSeek graph invoke success: responseLength={}", responseText.length());
        return responseText;
    }

    private ChatRequest buildRequest(String prompt, String modelName) {
        ChatRequest request = new ChatRequest();
        request.setModel(modelName);
        request.setPrompt(prompt);
        request.setMessages(Collections.singletonList(
            Message.builder().role(Message.Role.USER).content(prompt).build()
        ));
        request.setStream(Boolean.TRUE);
        return request;
    }

    @Override
    public String getCategory() {
        return "deepseek";
    }
}

