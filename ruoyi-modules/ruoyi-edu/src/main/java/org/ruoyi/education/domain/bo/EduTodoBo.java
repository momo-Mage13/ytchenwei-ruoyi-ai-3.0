package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduTodo;

import java.util.Date;

/**
 * 学业待办业务对象 edu_todo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduTodo.class, reverseConvertGenerate = false)
public class EduTodoBo extends BaseEntity {

    /** 主键 */
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 待办标题 */
    @NotBlank(message = "待办标题不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 200, message = "待办标题长度不能超过200个字符")
    private String title;

    /** 业务类型 */
    private String bizType;

    /** 业务ID */
    private Long bizId;

    /** 截止时间 */
    private Date dueTime;

    /** 优先级 */
    private Integer priority;

    /** 状态 */
    private Integer status;
}
