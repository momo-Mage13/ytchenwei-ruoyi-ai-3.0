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
 * 随堂测验对象 edu_quiz
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_quiz")
public class EduQuiz extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 测验标题 */
    private String title;

    /** 说明 */
    private String description;

    /** 状态 0草稿 1已发布 2已结束 */
    private Integer status;

    /** 建议作答时长（分钟） */
    private Integer duration;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    @TableLogic
    private Integer isDeleted;
}
