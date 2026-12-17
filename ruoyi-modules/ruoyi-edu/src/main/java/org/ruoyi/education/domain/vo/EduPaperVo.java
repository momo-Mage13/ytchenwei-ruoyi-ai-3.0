package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 组卷与任务模板视图对象 edu_paper
 */
@Data
public class EduPaperVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 课程名（聚合） */
    private String courseName;

    /** 教师ID */
    private Long teacherId;

    /** 试卷/任务标题 */
    private String title;

    /** 类型 exam试卷 task任务 */
    private String paperType;

    /** 知识点范围 */
    private String knowledgeScope;

    /** 难度1-5 */
    private Integer difficulty;

    /** 状态 0草稿 1已保存 2已发布 */
    private Integer status;

    /** 截止时间 */
    private Date deadline;

    /** 总分 */
    private BigDecimal totalScore;

    /** 题目数 */
    private Integer questionCount;

    /** 创建时间 */
    private Date createTime;
}
