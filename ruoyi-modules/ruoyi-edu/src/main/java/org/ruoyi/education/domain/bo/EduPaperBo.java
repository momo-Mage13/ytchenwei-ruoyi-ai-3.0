package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 组卷与任务模板业务对象 edu_paper
 */
@Data
public class EduPaperBo {

    /** 主键 */
    private Long id;

    /** 课程ID */
    @NotNull(message = "课程不能为空", groups = {org.ruoyi.common.core.validate.AddGroup.class})
    private Long courseId;

    /** 试卷/任务标题 */
    @NotBlank(message = "标题不能为空", groups = {org.ruoyi.common.core.validate.AddGroup.class})
    private String title;

    /** 类型 exam试卷 task任务 */
    private String paperType;

    /** 知识点范围 */
    private String knowledgeScope;

    /** 难度1-5 */
    private Integer difficulty;

    /** 状态 */
    private Integer status;

    /** 截止时间 */
    private Date deadline;

    /** 总分 */
    private BigDecimal totalScore;

    /** 题目ID列表（按顺序） */
    private List<Long> questionIds;

    /** 每题分值（与 questionIds 一一对应，可空则均分） */
    private List<BigDecimal> scores;
}
