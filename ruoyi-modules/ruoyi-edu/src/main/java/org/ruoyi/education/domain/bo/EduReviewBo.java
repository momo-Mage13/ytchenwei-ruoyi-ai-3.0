package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 教师批阅业务对象（作业/实训复核共用）
 */
@Data
public class EduReviewBo {

    @NotNull(message = "提交记录不能为空")
    private Long submissionId;

    @NotNull(message = "评分不能为空")
    @DecimalMin(value = "0", message = "评分不能小于0")
    @DecimalMax(value = "100", message = "评分不能超过100")
    private BigDecimal score;

    private String comment;
}
