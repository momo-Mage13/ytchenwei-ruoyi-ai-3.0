package org.ruoyi.education.config;

import lombok.RequiredArgsConstructor;
import org.ruoyi.education.websocket.EduWebSocketHandler;
import org.ruoyi.education.websocket.EduWebSocketInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * 教育模块WebSocket配置
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class EduWebSocketConfig implements WebSocketConfigurer {

    private final EduWebSocketHandler eduWebSocketHandler;
    private final EduWebSocketInterceptor eduWebSocketInterceptor;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册教育模块WebSocket端点
        registry.addHandler(eduWebSocketHandler, "/ws/edu")
                .addInterceptors(eduWebSocketInterceptor)
                .setAllowedOrigins("*");
    }
}
