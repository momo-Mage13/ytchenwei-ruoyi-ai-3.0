package org.ruoyi.service;

/**
 * LLM 流式监听器（对业务模块暴露，不依赖 langchain4j）。
 */
public interface LlmStreamListener {

    /**
     * 开始回调。
     */
    default void onStart(String modelName, String category) {
    }

    /**
     * 轨迹回调（路由、完成、降级等过程信息）。
     */
    default void onTrace(String stage, String detail) {
    }

    /**
     * 增量分片回调。
     */
    void onChunk(String chunk);

    /**
     * 完成回调。
     */
    default void onComplete(String fullText) {
    }

    /**
     * 失败回调。
     */
    default void onError(String errorMessage, Throwable throwable) {
    }
}

