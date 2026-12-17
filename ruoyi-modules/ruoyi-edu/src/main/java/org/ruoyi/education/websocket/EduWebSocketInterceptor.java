package org.ruoyi.education.websocket;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.core.domain.model.LoginUser;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * 教育模块WebSocket拦截器
 * 握手时校验sa-token，userId一律以令牌解析结果为准，防止伪造参数冒充他人
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class EduWebSocketInterceptor implements HandshakeInterceptor {

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String query = request.getURI().getQuery();
        String token = getParam(query, "token");
        String roomId = getParam(query, "roomId");
        if (StrUtil.isBlank(token)) {
            log.warn("WebSocket握手被拒绝：缺少token参数");
            return false;
        }

        LoginUser loginUser;
        try {
            loginUser = LoginHelper.getLoginUser(token);
        } catch (Exception e) {
            log.warn("WebSocket握手被拒绝：token校验异常 {}", e.getMessage());
            return false;
        }
        if (loginUser == null || loginUser.getUserId() == null) {
            log.warn("WebSocket握手被拒绝：token无效或已过期");
            return false;
        }

        attributes.put("userId", loginUser.getUserId());
        if (StrUtil.isNotBlank(roomId)) {
            attributes.put("roomId", roomId);
        }
        log.info("WebSocket握手成功，用户: {}", loginUser.getUserId());
        return true;
    }

    private String getParam(String query, String name) {
        if (StrUtil.isBlank(query)) {
            return null;
        }
        for (String param : query.split("&")) {
            String[] keyValue = param.split("=", 2);
            if (keyValue.length == 2 && name.equals(keyValue[0])) {
                return keyValue[1];
            }
        }
        return null;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        if (exception != null) {
            log.error("WebSocket握手失败", exception);
        }
    }
}
