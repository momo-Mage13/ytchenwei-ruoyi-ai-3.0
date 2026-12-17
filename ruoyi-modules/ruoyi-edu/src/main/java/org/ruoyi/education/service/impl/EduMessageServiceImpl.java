package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduNotification;
import org.ruoyi.education.domain.EduTodo;
import org.ruoyi.education.domain.bo.EduTodoBo;
import org.ruoyi.education.domain.vo.EduNotificationVo;
import org.ruoyi.education.domain.vo.EduTodoVo;
import org.ruoyi.education.mapper.EduNotificationMapper;
import org.ruoyi.education.mapper.EduTodoMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduMessageService;
import org.ruoyi.system.domain.EduStudent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 统一消息与学业待办 Service 业务层处理
 */
@RequiredArgsConstructor
@Service
public class EduMessageServiceImpl implements IEduMessageService {

    private final EduNotificationMapper notificationMapper;
    private final EduTodoMapper todoMapper;
    private final IEduEnrollmentService enrollmentService;

    // ================= 通知 =================

    @Override
    public TableDataInfo<EduNotificationVo> notificationPage(Integer isRead, PageQuery pageQuery) {
        Page<EduNotificationVo> page = notificationMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduNotification.class)
                .eq(EduNotification::getReceiverId, LoginHelper.getUserId())
                .eq(isRead != null, EduNotification::getIsRead, isRead)
                .orderByDesc(EduNotification::getCreateTime));
        return TableDataInfo.build(page);
    }

    @Override
    public long unreadCount() {
        Long count = notificationMapper.selectCount(
            Wrappers.lambdaQuery(EduNotification.class)
                .eq(EduNotification::getReceiverId, LoginHelper.getUserId())
                .eq(EduNotification::getIsRead, 0));
        return count == null ? 0 : count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markRead(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        List<EduNotification> list = notificationMapper.selectList(
            Wrappers.lambdaQuery(EduNotification.class)
                .in(EduNotification::getId, ids)
                .eq(EduNotification::getReceiverId, LoginHelper.getUserId()));
        Date now = new Date();
        list.forEach(n -> {
            n.setIsRead(1);
            n.setReadTime(now);
        });
        list.forEach(notificationMapper::updateById);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean markAllRead() {
        List<EduNotification> list = notificationMapper.selectList(
            Wrappers.lambdaQuery(EduNotification.class)
                .eq(EduNotification::getReceiverId, LoginHelper.getUserId())
                .eq(EduNotification::getIsRead, 0));
        Date now = new Date();
        list.forEach(n -> {
            n.setIsRead(1);
            n.setReadTime(now);
        });
        list.forEach(notificationMapper::updateById);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void send(List<Long> receiverIds, String title, String content, String bizType, Long bizId) {
        if (receiverIds == null || receiverIds.isEmpty()) {
            return;
        }
        for (Long receiverId : receiverIds.stream().filter(Objects::nonNull).distinct().toList()) {
            EduNotification notification = new EduNotification();
            notification.setReceiverId(receiverId);
            notification.setTitle(title);
            notification.setContent(content);
            notification.setBizType(bizType);
            notification.setBizId(bizId);
            notification.setIsRead(0);
            notificationMapper.insert(notification);
        }
    }

    // ================= 待办 =================

    @Override
    public TableDataInfo<EduTodoVo> todoPage(EduTodoBo bo, PageQuery pageQuery) {
        Page<EduTodoVo> page = todoMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduTodo.class)
                .eq(EduTodo::getUserId, LoginHelper.getUserId())
                .eq(bo.getStatus() != null, EduTodo::getStatus, bo.getStatus())
                .eq(bo.getCourseId() != null, EduTodo::getCourseId, bo.getCourseId())
                .orderByAsc(EduTodo::getStatus)
                .orderByDesc(EduTodo::getPriority)
                .orderByAsc(EduTodo::getDueTime));
        return TableDataInfo.build(page);
    }

    @Override
    public Map<String, Object> todoSummary() {
        Long userId = LoginHelper.getUserId();
        List<EduTodo> pending = todoMapper.selectList(
            Wrappers.lambdaQuery(EduTodo.class)
                .eq(EduTodo::getUserId, userId)
                .eq(EduTodo::getStatus, 0));
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("pendingCount", pending.size());
        LocalDate today = LocalDate.now();
        long dueToday = pending.stream().filter(t -> t.getDueTime() != null
            && toLocalDate(t.getDueTime()).isEqual(today)).count();
        long overdue = pending.stream().filter(t -> t.getDueTime() != null
            && toLocalDate(t.getDueTime()).isBefore(today)).count();
        summary.put("dueToday", dueToday);
        summary.put("overdue", overdue);
        return summary;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addTodo(EduTodoBo bo) {
        EduTodo todo = MapstructUtils.convert(bo, EduTodo.class);
        todo.setUserId(LoginHelper.getUserId());
        if (todo.getStatus() == null) {
            todo.setStatus(0);
        }
        if (todo.getPriority() == null) {
            todo.setPriority(priorityOf(todo.getDueTime()));
        }
        return todoMapper.insert(todo) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean completeTodo(Long id) {
        EduTodo todo = requireOwnTodo(id);
        todo.setStatus(1);
        todo.setFinishTime(new Date());
        return todoMapper.updateById(todo) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reopenTodo(Long id) {
        EduTodo todo = requireOwnTodo(id);
        todo.setStatus(0);
        todo.setFinishTime(null);
        return todoMapper.updateById(todo) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteTodos(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        ids.forEach(this::requireOwnTodo);
        return todoMapper.deleteByIds(ids) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncHomeworkPublished(Long homeworkId, Long courseId, String title, Date deadline) {
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        List<Long> userIds = students.stream()
            .map(EduStudent::getUserId).filter(Objects::nonNull).distinct().toList();
        if (userIds.isEmpty()) {
            return;
        }
        int priority = priorityOf(deadline);
        for (Long userId : userIds) {
            // 同一作业同一学生只生成一次待办
            Long exists = todoMapper.selectCount(
                Wrappers.lambdaQuery(EduTodo.class)
                    .eq(EduTodo::getUserId, userId)
                    .eq(EduTodo::getBizType, "homework")
                    .eq(EduTodo::getBizId, homeworkId));
            if (exists != null && exists > 0) {
                continue;
            }
            EduTodo todo = new EduTodo();
            todo.setUserId(userId);
            todo.setCourseId(courseId);
            todo.setTitle("完成作业：" + title);
            todo.setBizType("homework");
            todo.setBizId(homeworkId);
            todo.setDueTime(deadline);
            todo.setPriority(priority);
            todo.setStatus(0);
            todo.setSortOrder(0);
            todoMapper.insert(todo);
        }
        send(userIds, "新作业发布：" + title,
            deadline == null ? "请及时完成作业" : "截止时间：" + deadline, "homework", homeworkId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncPaperPublished(Long paperId, Long courseId, String title, Date deadline) {
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        List<Long> userIds = students.stream()
            .map(EduStudent::getUserId).filter(Objects::nonNull).distinct().toList();
        if (userIds.isEmpty()) {
            return;
        }
        int priority = priorityOf(deadline);
        for (Long userId : userIds) {
            Long exists = todoMapper.selectCount(
                Wrappers.lambdaQuery(EduTodo.class)
                    .eq(EduTodo::getUserId, userId)
                    .eq(EduTodo::getBizType, "paper")
                    .eq(EduTodo::getBizId, paperId));
            if (exists != null && exists > 0) {
                continue;
            }
            EduTodo todo = new EduTodo();
            todo.setUserId(userId);
            todo.setCourseId(courseId);
            todo.setTitle("完成任务：" + title);
            todo.setBizType("paper");
            todo.setBizId(paperId);
            todo.setDueTime(deadline);
            todo.setPriority(priority);
            todo.setStatus(0);
            todo.setSortOrder(0);
            todoMapper.insert(todo);
        }
        send(userIds, "新任务发布：" + title,
            deadline == null ? "请及时完成任务" : "截止时间：" + deadline, "paper", paperId);
    }

    // ================= 私有 =================

    private EduTodo requireOwnTodo(Long id) {
        EduTodo todo = todoMapper.selectById(id);
        if (todo == null) {
            throw new ServiceException("待办不存在");
        }
        if (!Objects.equals(todo.getUserId(), LoginHelper.getUserId())) {
            throw new ServiceException("无权操作他人待办");
        }
        return todo;
    }

    /**
     * 截止时间越近优先级越高：3 天内高，7 天内中，其余低
     */
    private int priorityOf(Date dueTime) {
        if (dueTime == null) {
            return 1;
        }
        long hours = Duration.between(new Date().toInstant(), dueTime.toInstant()).toHours();
        if (hours <= 72) {
            return 3;
        }
        if (hours <= 168) {
            return 2;
        }
        return 1;
    }

    private LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
