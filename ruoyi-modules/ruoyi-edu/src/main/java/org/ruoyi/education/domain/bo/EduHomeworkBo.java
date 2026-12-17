package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduHomework;

import java.util.Date;

/**
 * 编程作业业务对象 edu_homework
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduHomework.class, reverseConvertGenerate = false)
public class EduHomeworkBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    @NotNull(message = "课程不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long courseId;

    @NotBlank(message = "作业标题不能为空", groups = { AddGroup.class, EditGroup.class })
    private String title;

    private String description;

    private String starterCode;

    private String knowledgePoints;

    private Date startTime;

    private Date deadline;

    private Integer status;

    /** 查询条件：按标题模糊 */
    private String keyword;

    /**
     * 编程语言（c/cpp/java/python，默认c）
     */
    private String language;

    /** 作业要求附件ID串（逗号分隔） */
    private String attachmentIds;
}
