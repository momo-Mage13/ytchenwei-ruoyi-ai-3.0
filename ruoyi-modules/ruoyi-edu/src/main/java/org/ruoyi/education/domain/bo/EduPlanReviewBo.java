package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 阶段复盘 Bo */
@Data
public class EduPlanReviewBo {

    @NotNull(message = "计划不能为空")
    private Long planId;

    @NotBlank(message = "阶段标签不能为空")
    private String periodLabel;

    private String summary;

    private String achievement;

    private String nextFocus;
}
