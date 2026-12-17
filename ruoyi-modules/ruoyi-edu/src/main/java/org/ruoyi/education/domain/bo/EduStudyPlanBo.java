package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

/** 自主学习计划 Bo */
@Data
public class EduStudyPlanBo {

    private Long id;

    private Long courseId;

    @NotBlank(message = "计划标题不能为空")
    private String title;

    private String targetDesc;

    private LocalDate planStart;

    private LocalDate planEnd;

    /** 0进行中 1已完成 2已搁置 */
    private Integer status;
}
