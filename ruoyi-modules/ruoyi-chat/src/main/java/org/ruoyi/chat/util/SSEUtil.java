package org.ruoyi.chat.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import java.io.IOException;

/**
 * SSE 工具类。
 */
@Slf4j
public class SSEUtil {

    /**
     * 发送 SSE 错误事件。
     *
     * @param sseEmitter   SSE 事件对象
     * @param errorMessage 错误信息
     */
    public static void sendErrorEvent(ResponseBodyEmitter sseEmitter, String errorMessage) {
        if (sseEmitter instanceof SseErrorAware errorAware) {
            errorAware.onErrorEvent(errorMessage);
            return;
        }
        try {
            sseEmitter.send(errorMessage);
        } catch (IOException e) {
            log.error("SSE send failed: {}", e.getMessage());
        }
        // 不中断，由上层决定是否重试、降级或关闭
    }
}

