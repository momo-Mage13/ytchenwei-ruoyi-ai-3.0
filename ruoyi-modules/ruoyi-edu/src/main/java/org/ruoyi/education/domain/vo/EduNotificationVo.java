package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduNotification;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 通知消息视图对象 edu_notification
 */
@Data
@AutoMapper(target = EduNotification.class)
public class EduNotificationVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 接收人用户ID */
    private Long receiverId;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 业务类型 */
    private String bizType;

    /** 业务ID */
    private Long bizId;

    /** 是否已读 */
    private Integer isRead;

    /** 阅读时间 */
    private Date readTime;

    /** 创建时间 */
    private Date createTime;
}
