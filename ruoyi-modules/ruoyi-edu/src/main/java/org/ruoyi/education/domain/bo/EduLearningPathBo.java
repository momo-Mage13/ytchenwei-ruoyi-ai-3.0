package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduLearningPath;

import java.math.BigDecimal;

/**
 * 学习路径业务对象 edu_learning_path
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduLearningPath.class, reverseConvertGenerate = false)
public class EduLearningPathBo extends BaseEntity {

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {EditGroup.class})
    private Long id;

    /**
     * 学生ID
     */
    @NotNull(message = "学生ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long studentId;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 学习路径名称
     */
    @NotBlank(message = "学习路径名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String pathName;

    /**
     * 学习路径数据(JSON格式)
     */
    private String pathData;

    /**
     * 当前学习步骤
     */
    private Integer currentStep;

    /**
     * 总步骤数
     */
    private Integer totalSteps;

    /**
     * 学习进度(百分比)
     */
    private BigDecimal progress;

    /**
     * 是否AI生成(0否 1是)
     */
    private Integer aiGenerated;

    /**
     * 状态(0进行中 1已完成 2已暂停)
     */
    private String status;

    /**
     * 备注
     */
    private String remark;
}
