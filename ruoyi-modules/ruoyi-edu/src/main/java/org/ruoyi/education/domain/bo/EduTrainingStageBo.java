package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduTrainingStage;

/**
 * 实训关卡业务对象 edu_training_stage
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduTrainingStage.class, reverseConvertGenerate = false)
public class EduTrainingStageBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    @NotNull(message = "实训不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long trainingId;

    @NotBlank(message = "关卡名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    private String description;

    private String guidance;

    private String starterCode;

    /**
     * 编程语言（c/cpp/java/python，默认c）
     */
    private String language;

    private String knowledgePoints;

    private Integer passScore;

    private Integer sortOrder;

    private Integer status;
}
