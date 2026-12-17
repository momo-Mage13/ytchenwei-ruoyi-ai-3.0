package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.bo.EduTodoBo;
import org.ruoyi.education.domain.vo.EduNotificationVo;
import org.ruoyi.education.domain.vo.EduTodoVo;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 统一消息与学业待办 Service 接口
 */
public interface IEduMessageService {

    // ================= 通知 =================

    /** 我的消息（分页，可按已读状态过滤） */
    TableDataInfo<EduNotificationVo> notificationPage(Integer isRead, PageQuery pageQuery);

    /** 我的未读数 */
    long unreadCount();

    /** 标记已读 */
    Boolean markRead(List<Long> ids);

    /** 全部标记已读 */
    Boolean markAllRead();

    /** 发送通知给指定用户 */
    void send(List<Long> receiverIds, String title, String content, String bizType, Long bizId);

    // ================= 待办 =================

    /** 我的待办（分页） */
    TableDataInfo<EduTodoVo> todoPage(EduTodoBo bo, PageQuery pageQuery);

    /** 待办概览：待办数、今日截止数、已逾期数 */
    Map<String, Object> todoSummary();

    /** 新增待办（本人） */
    Boolean addTodo(EduTodoBo bo);

    /** 完成待办 */
    Boolean completeTodo(Long id);

    /** 重新打开待办 */
    Boolean reopenTodo(Long id);

    /** 删除待办 */
    Boolean deleteTodos(List<Long> ids);

    /**
     * 作业发布联动：为选课学生生成待办与通知
     *
     * @param homeworkId 作业ID
     * @param courseId   课程ID
     * @param title      作业标题
     * @param deadline   截止时间
     */
    void syncHomeworkPublished(Long homeworkId, Long courseId, String title, Date deadline);

    /**
     * 组卷发布联动：为选课学生生成待办与通知（试卷/任务）
     *
     * @param paperId   试卷ID
     * @param courseId  课程ID
     * @param title     试卷/任务标题
     * @param deadline  截止时间（可空）
     */
    void syncPaperPublished(Long paperId, Long courseId, String title, Date deadline);
}
