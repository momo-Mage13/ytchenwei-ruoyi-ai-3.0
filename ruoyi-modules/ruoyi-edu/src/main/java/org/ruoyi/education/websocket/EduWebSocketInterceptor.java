package org.ruoyi.education.websocket;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * 教育模块WebSocket拦截器
 * 用于握手时验证和参数提取
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Slf4j
@Component
public class EduWebSocketInterceptor implements HandshakeInterceptor {

    /**
     * 握手前
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        // 从URL参数中获取userId和roomId
        String query = request.getURI().getQuery();
        if (StrUtil.isNotBlank(query)) {
            String[] params = query.split("&");
            for (String param : params) {
                String[] keyValue = param.split("=");
                if (keyValue.length == 2) {
                    String key = keyValue[0];
                    String value = keyValue[1];
                    
                    if ("userId".equals(key)) {
                        try {
                            attributes.put("userId", Long.parseLong(value));
                        } catch (NumberFormatException e) {
                            log.error("无效的用户ID: {}", value);
                            return false;
                        }
                    } else if ("roomId".equals(key)) {
                        attributes.put("roomId", value);
                    }
                }
            }
        }

        // 也可以从Header或Session中获取用户信息
        // 这里需要根据实际项目的认证方式调整
        
        log.info("WebSocket握手请求，属性: {}", attributes);
        return true;
    }

    /**
     * 握手后
     */
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            log.error("WebSocket握手失败", exception);
        }
    }
}
