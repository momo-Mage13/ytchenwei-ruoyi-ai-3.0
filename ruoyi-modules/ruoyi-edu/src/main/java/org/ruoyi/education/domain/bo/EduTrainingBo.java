package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduTraining;

/**
 * 实训项目业务对象 edu_training
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduTraining.class, reverseConvertGenerate = false)
public class EduTrainingBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    @NotNull(message = "课程不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long courseId;

    @NotBlank(message = "实训名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    private String intro;

    /** 任务书富文本 */
    private String taskBook;

    /** 指导书富文本 */
    private String guideBook;

    /** 0自由 1闯关 */
    private Integer gateMode;

    private Integer difficulty;

    private Integer hours;

    private Integer sortOrder;

    private Integer status;

    /** 查询条件：按名称模糊 */
    private String keyword;
}
