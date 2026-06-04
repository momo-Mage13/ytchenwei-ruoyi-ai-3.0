package org.ruoyi.education.websocket;

import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.holder.WebSocketSessionHolder;
import org.ruoyi.common.chat.utils.WebSocketUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 教育模块WebSocket处理器
 * 用于实时聊天、互动教学等场景
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Slf4j
@Component
public class EduWebSocketHandler extends TextWebSocketHandler {

    /**
     * 房间ID -> 会话列表的映射
     * 支持群组聊天功能
     */
    private static final Map<String, ConcurrentHashMap<Long, WebSocketSession>> ROOM_SESSIONS = new ConcurrentHashMap<>();

    /**
     * 连接建立成功后调用
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 获取用户ID和房间ID
        Long userId = getUserId(session);
        String roomId = getRoomId(session);

        if (userId != null) {
            // 添加到全局会话
            WebSocketSessionHolder.addSession(String.valueOf(userId), session);

            // 添加到房间会话
            if (roomId != null) {
                addSessionToRoom(roomId, userId, session);
                log.info("用户{}加入房间{}", userId, roomId);
                
                // 发送欢迎消息
                sendWelcomeMessage(session, userId, roomId);
            }

            log.info("WebSocket连接建立成功，用户ID: {}", userId);
        }
    }

    /**
     * 接收客户端消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.info("收到WebSocket消息: {}", payload);

        try {
            // 解析消息
            EduWebSocketMessage eduMessage = JSONUtil.toBean(payload, EduWebSocketMessage.class);

            // 处理心跳
            if ("ping".equals(eduMessage.getType())) {
                sendMessage(session, new EduWebSocketMessage("pong", "心跳响应", null));
                return;
            }

            // 根据消息类型处理
            handleMessage(session, eduMessage);

        } catch (Exception e) {
            log.error("处理WebSocket消息失败", e);
            sendErrorMessage(session, "消息处理失败: " + e.getMessage());
        }
    }

    /**
     * 连接关闭后调用
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = getUserId(session);
        String roomId = getRoomId(session);

        if (userId != null) {
            // 从全局会话移除
            WebSocketSessionHolder.removeSession(String.valueOf(userId));

            // 从房间会话移除
            if (roomId != null) {
                removeSessionFromRoom(roomId, userId);
                log.info("用户{}离开房间{}", userId, roomId);
            }

            log.info("WebSocket连接关闭，用户ID: {}, 状态: {}", userId, status);
        }
    }

    /**
     * 传输错误
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        Long userId = getUserId(session);
        log.error("WebSocket传输错误，用户ID: {}", userId, exception);
    }

    /**
     * 处理业务消息
     */
    private void handleMessage(WebSocketSession session, EduWebSocketMessage message) {
        String type = message.getType();
        String roomId = getRoomId(session);

        switch (type) {
            case "chat":
                // 聊天消息
                handleChatMessage(session, message, roomId);
                break;
            case "question":
                // 提问消息
                handleQuestionMessage(session, message, roomId);
                break;
            case "answer":
                // 回答消息
                handleAnswerMessage(session, message, roomId);
                break;
            default:
                log.warn("未知的消息类型: {}", type);
        }
    }

    /**
     * 处理聊天消息
     */
    private void handleChatMessage(WebSocketSession session, EduWebSocketMessage message, String roomId) {
        if (roomId != null) {
            // 广播到房间
            broadcastToRoom(roomId, message);
        } else {
            // 发送给指定用户
            Long targetUserId = message.getTargetUserId();
            if (targetUserId != null) {
                WebSocketUtils.sendMessage(targetUserId, JSONUtil.toJsonStr(message));
            }
        }
    }

    /**
     * 处理提问消息
     */
    private void handleQuestionMessage(WebSocketSession session, EduWebSocketMessage message, String roomId) {
        // 可以集成AI自动回答或转发给教师
        log.info("收到提问: {}", message.getContent());
        
        // TODO: 调用AI服务生成回答
        // 这里可以异步调用AI服务
        
        // 暂时返回确认消息
        EduWebSocketMessage confirmMsg = new EduWebSocketMessage(
            "question_received", 
            "问题已收到，正在处理...", 
            null
        );
        sendMessage(session, confirmMsg);
    }

    /**
     * 处理回答消息
     */
    private void handleAnswerMessage(WebSocketSession session, EduWebSocketMessage message, String roomId) {
        if (roomId != null) {
            // 广播回答到房间
            broadcastToRoom(roomId, message);
        }
    }

    /**
     * 广播消息到房间
     */
    private void broadcastToRoom(String roomId, EduWebSocketMessage message) {
        ConcurrentHashMap<Long, WebSocketSession> roomSessions = ROOM_SESSIONS.get(roomId);
        if (roomSessions != null) {
            String jsonMessage = JSONUtil.toJsonStr(message);
            roomSessions.forEach((userId, session) -> {
                try {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(jsonMessage));
                    }
                } catch (Exception e) {
                    log.error("发送消息给用户{}失败", userId, e);
                }
            });
        }
    }

    /**
     * 发送消息
     */
    private void sendMessage(WebSocketSession session, EduWebSocketMessage message) {
        try {
            if (session.isOpen()) {
                session.sendMessage(new TextMessage(JSONUtil.toJsonStr(message)));
            }
        } catch (Exception e) {
            log.error("发送消息失败", e);
        }
    }

    /**
     * 发送错误消息
     */
    private void sendErrorMessage(WebSocketSession session, String errorMsg) {
        EduWebSocketMessage errorMessage = new EduWebSocketMessage("error", errorMsg, null);
        sendMessage(session, errorMessage);
    }

    /**
     * 发送欢迎消息
     */
    private void sendWelcomeMessage(WebSocketSession session, Long userId, String roomId) {
        EduWebSocketMessage welcomeMsg = new EduWebSocketMessage(
            "welcome",
            "欢迎加入" + roomId,
            null
        );
        sendMessage(session, welcomeMsg);
    }

    /**
     * 添加会话到房间
     */
    private void addSessionToRoom(String roomId, Long userId, WebSocketSession session) {
        ROOM_SESSIONS.computeIfAbsent(roomId, k -> new ConcurrentHashMap<>())
                     .put(userId, session);
    }

    /**
     * 从房间移除会话
     */
    private void removeSessionFromRoom(String roomId, Long userId) {
        ConcurrentHashMap<Long, WebSocketSession> roomSessions = ROOM_SESSIONS.get(roomId);
        if (roomSessions != null) {
            roomSessions.remove(userId);
            if (roomSessions.isEmpty()) {
                ROOM_SESSIONS.remove(roomId);
            }
        }
    }

    /**
     * 获取用户ID
     */
    private Long getUserId(WebSocketSession session) {
        Object userId = session.getAttributes().get("userId");
        if (userId instanceof Long) {
            return (Long) userId;
        } else if (userId instanceof String) {
            return Long.parseLong((String) userId);
        }
        return null;
    }

    /**
     * 获取房间ID
     */
    private String getRoomId(WebSocketSession session) {
        return (String) session.getAttributes().get("roomId");
    }
}
