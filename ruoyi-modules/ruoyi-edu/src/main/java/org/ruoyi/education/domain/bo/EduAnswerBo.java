package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 选择题作答业务对象
 */
@Data
public class EduAnswerBo {

    @NotNull(message = "题目不能为空")
    private Long questionId;

    @NotBlank(message = "答案不能为空")
    private String answer;
}
