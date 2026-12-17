package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 代码诊断提交业务对象
 */
@Data
public class EduDiagnosisSubmitBo {

    /** 待诊断的代码 */
    @NotBlank(message = "代码不能为空")
    private String code;

    /** 编程语言（c/cpp/java/python，默认c） */
    private String language;

    /** 课程ID（可选，用于知识点上下文） */
    private Long courseId;
}
