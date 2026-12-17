package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduTodo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 学业待办视图对象 edu_todo
 */
@Data
@AutoMapper(target = EduTodo.class)
public class EduTodoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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

    /** 完成时间 */
    private Date finishTime;

    /** 创建时间 */
    private Date createTime;
}
