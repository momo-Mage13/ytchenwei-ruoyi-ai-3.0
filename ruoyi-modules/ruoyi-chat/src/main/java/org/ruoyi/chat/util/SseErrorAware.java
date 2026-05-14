package org.ruoyi.chat.util;

/**
 * 可接收 SSE 错误事件的扩展点。
 */
public interface SseErrorAware {

    /**
     * 当 SSEUtil 发送错误事件时触发。
     */
    void onErrorEvent(String errorMessage);
}

