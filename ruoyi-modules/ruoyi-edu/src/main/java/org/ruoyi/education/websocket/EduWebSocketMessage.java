package org.ruoyi.education.websocket;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 教育模块WebSocket消息
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EduWebSocketMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息类型
     * chat - 聊天消息
     * question - 提问
     * answer - 回答
     * system - 系统消息
     * welcome - 欢迎消息
     * pong - 心跳响应
     * error - 错误消息
     */
    private String type;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 发送者ID
     */
    private Long senderId;

    /**
     * 发送者名称
     */
    private String senderName;

    /**
     * 目标用户ID(私聊时使用)
     */
    private Long targetUserId;

    /**
     * 房间ID
     */
    private String roomId;

    /**
     * 时间戳
     */
    private LocalDateTime timestamp;

    /**
     * 附加数据
     */
    private Object data;

    public EduWebSocketMessage(String type, String content, Long senderId) {
        this.type = type;
        this.content = content;
        this.senderId = senderId;
        this.timestamp = LocalDateTime.now();
    }
}
