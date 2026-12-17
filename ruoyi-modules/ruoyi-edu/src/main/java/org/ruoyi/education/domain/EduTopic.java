package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 课程研讨议题对象 edu_topic
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_topic")
public class EduTopic extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 发起人ID */
    private Long studentId;

    /** 议题标题 */
    private String title;

    /** 详细内容 */
    private String content;

    /** 是否匿名 */
    private Integer anonymous;

    /** 状态 0开放 1已采纳 2已关闭 */
    private Integer status;

    /** 回复数 */
    private Integer replyCount;

    @TableLogic
    private Integer isDeleted;
}
