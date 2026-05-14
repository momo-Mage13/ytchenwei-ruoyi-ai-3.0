package org.ruoyi.service;

import org.ruoyi.common.chat.request.ChatRequest;

/**
 * 统一 LLM 网关服务。
 * 业务模块通过本接口调用模型，无需直接依赖 langchain4j。
 */
public interface ILlmGatewayService {

    /**
     * 流式调用（异步）。
     */
    void stream(ChatRequest chatRequest, LlmStreamListener streamListener);

    /**
     * 同步调用（使用默认超时）。
     */
    String invoke(ChatRequest chatRequest);

    /**
     * 同步调用（自定义超时，毫秒）。
     */
    String invoke(ChatRequest chatRequest, long timeoutMillis);
}

