package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.util.Date;

/**
 * 通知消息对象 edu_notification
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_notification")
public class EduNotification extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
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

    /** 是否已读 0未读 1已读 */
    private Integer isRead;

    /** 阅读时间 */
    private Date readTime;

    @TableLogic
    private Integer isDeleted;
}
