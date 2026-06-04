package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.chat.holder.WebSocketSessionHolder;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.common.web.core.BaseController;
import org.ruoyi.education.websocket.EduWebSocketMessage;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashMap;
import java.util.Map;

/**
 * 教育模块WebSocket消息推送Controller
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/ws")
public class EduWebSocketController extends BaseController {

    /**
     * 向指定用户发送消息
     *
     * @param userId  用户ID
     * @param message 消息内容
     */
    @SaCheckPermission("education:ws:send")
    @Log(title = "WebSocket消息", businessType = BusinessType.OTHER)
    @PostMapping("/sendToUser/{userId}")
    public R<Void> sendToUser(@PathVariable Long userId, @RequestBody EduWebSocketMessage message) {
        WebSocketSession session = WebSocketSessionHolder.getSessions(userId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(JSONUtil.toJsonStr(message)));
                return R.ok();
            } catch (Exception e) {
                return R.fail("发送消息失败: " + e.getMessage());
            }
        }
        return R.fail("用户不在线");
    }

    /**
     * 发送系统通知
     *
     * @param userId  用户ID
     * @param content 通知内容
     */
    @SaCheckPermission("education:ws:notify")
    @Log(title = "系统通知", businessType = BusinessType.OTHER)
    @PostMapping("/notify/{userId}")
    public R<Void> sendNotification(@PathVariable Long userId, @RequestParam String content) {
        EduWebSocketMessage message = new EduWebSocketMessage("notification", content, null);
        WebSocketSession session = WebSocketSessionHolder.getSessions(userId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(JSONUtil.toJsonStr(message)));
                return R.ok();
            } catch (Exception e) {
                return R.fail("发送通知失败: " + e.getMessage());
            }
        }
        return R.fail("用户不在线");
    }
}
