package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduTodoBo;
import org.ruoyi.education.domain.vo.EduNotificationVo;
import org.ruoyi.education.domain.vo.EduTodoVo;
import org.ruoyi.education.service.IEduMessageService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 统一消息与学业待办
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/message")
public class EduMessageController {

    private final IEduMessageService messageService;

    // ================= 通知 =================

    /**
     * 我的消息（分页）
     */
    @SaCheckPermission("education:message:list")
    @GetMapping("/notifications")
    public TableDataInfo<EduNotificationVo> notifications(@RequestParam(required = false) Integer isRead,
                                                          PageQuery pageQuery) {
        return messageService.notificationPage(isRead, pageQuery);
    }

    /**
     * 我的未读消息数
     */
    @SaCheckPermission("education:message:list")
    @GetMapping("/notifications/unreadCount")
    public R<Long> unreadCount() {
        return R.ok(messageService.unreadCount());
    }

    /**
     * 标记消息已读
     */
    @SaCheckPermission("education:message:list")
    @PutMapping("/notifications/read/{ids}")
    public R<Void> markRead(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        messageService.markRead(List.of(ids));
        return R.ok();
    }

    /**
     * 全部标记已读
     */
    @SaCheckPermission("education:message:list")
    @PutMapping("/notifications/readAll")
    public R<Void> markAllRead() {
        messageService.markAllRead();
        return R.ok();
    }

    /**
     * 发送通知（教师/管理员）
     */
    @SaCheckPermission("education:message:send")
    @Log(title = "消息通知", businessType = BusinessType.INSERT)
    @PostMapping("/notifications/send")
    public R<Void> send(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<Number> raw = (List<Number>) body.get("receiverIds");
        if (raw == null || raw.isEmpty()) {
            return R.fail("接收人不能为空");
        }
        List<Long> receiverIds = raw.stream().map(Number::longValue).toList();
        String title = String.valueOf(body.get("title"));
        messageService.send(receiverIds, title,
            body.get("content") == null ? null : String.valueOf(body.get("content")),
            body.get("bizType") == null ? null : String.valueOf(body.get("bizType")),
            body.get("bizId") == null ? null : Long.valueOf(String.valueOf(body.get("bizId"))));
        return R.ok();
    }

    // ================= 待办 =================

    /**
     * 我的待办（分页）
     */
    @SaCheckPermission("education:message:list")
    @GetMapping("/todos")
    public TableDataInfo<EduTodoVo> todos(EduTodoBo bo, PageQuery pageQuery) {
        return messageService.todoPage(bo, pageQuery);
    }

    /**
     * 待办概览
     */
    @SaCheckPermission("education:message:list")
    @GetMapping("/todos/summary")
    public R<Map<String, Object>> todoSummary() {
        return R.ok(messageService.todoSummary());
    }

    /**
     * 新增待办
     */
    @SaCheckPermission("education:message:edit")
    @Log(title = "学业待办", businessType = BusinessType.INSERT)
    @PostMapping("/todos")
    public R<Void> addTodo(@Validated(AddGroup.class) @RequestBody EduTodoBo bo) {
        return toAjax(messageService.addTodo(bo));
    }

    /**
     * 完成待办
     */
    @SaCheckPermission("education:message:edit")
    @Log(title = "学业待办", businessType = BusinessType.UPDATE)
    @PutMapping("/todos/complete/{id}")
    public R<Void> complete(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return toAjax(messageService.completeTodo(id));
    }

    /**
     * 重新打开待办
     */
    @SaCheckPermission("education:message:edit")
    @Log(title = "学业待办", businessType = BusinessType.UPDATE)
    @PutMapping("/todos/reopen/{id}")
    public R<Void> reopen(@NotNull(message = "ID不能为空") @PathVariable Long id) {
        return toAjax(messageService.reopenTodo(id));
    }

    /**
     * 删除待办
     */
    @SaCheckPermission("education:message:edit")
    @Log(title = "学业待办", businessType = BusinessType.DELETE)
    @DeleteMapping("/todos/{ids}")
    public R<Void> removeTodos(@NotEmpty(message = "ID不能为空") @PathVariable Long[] ids) {
        return toAjax(messageService.deleteTodos(List.of(ids)));
    }

    private R<Void> toAjax(boolean ok) {
        return ok ? R.ok() : R.fail();
    }
}
