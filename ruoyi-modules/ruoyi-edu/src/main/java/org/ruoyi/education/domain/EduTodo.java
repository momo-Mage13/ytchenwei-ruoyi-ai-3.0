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
 * 学业待办对象 edu_todo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_todo")
public class EduTodo extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 课程ID */
    private Long courseId;

    /** 待办标题 */
    private String title;

    /** 业务类型 */
    private String bizType;

    /** 业务ID */
    private Long bizId;

    /** 截止时间 */
    private Date dueTime;

    /** 优先级 1低 2中 3高 */
    private Integer priority;

    /** 状态 0待办 1完成 */
    private Integer status;

    /** 排序权重 */
    private Integer sortOrder;

    /** 完成时间 */
    private Date finishTime;

    @TableLogic
    private Integer isDeleted;
}
