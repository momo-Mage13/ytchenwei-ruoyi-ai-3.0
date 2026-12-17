package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 实训工作台自定义运行业务对象
 */
@Data
public class EduTrainingRunBo {

    @NotNull(message = "关卡不能为空")
    private Long stageId;

    @NotBlank(message = "代码不能为空")
    private String code;

    /** 自定义标准输入（可为空） */
    private String stdin;
}
