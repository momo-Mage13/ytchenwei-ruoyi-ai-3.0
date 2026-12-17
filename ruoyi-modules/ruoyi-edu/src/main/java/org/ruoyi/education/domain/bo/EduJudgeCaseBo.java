package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduJudgeCase;

import java.math.BigDecimal;

/**
 * 测试用例业务对象 edu_judge_case
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduJudgeCase.class, reverseConvertGenerate = false)
public class EduJudgeCaseBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    @NotNull(message = "业务类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private Integer bizType;

    @NotNull(message = "业务ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizId;

    @NotBlank(message = "用例名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    private String inputText;

    @NotBlank(message = "期望输出不能为空", groups = { AddGroup.class, EditGroup.class })
    private String expectedOutput;

    private BigDecimal scoreWeight;

    private Integer sortOrder;

    private Integer status;
}
