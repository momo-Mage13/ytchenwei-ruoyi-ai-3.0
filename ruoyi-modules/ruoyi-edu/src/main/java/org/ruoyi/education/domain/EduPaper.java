package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 组卷与任务模板对象 edu_paper
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_paper")
public class EduPaper extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID */
    private Long courseId;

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

    @TableLogic
    private Integer isDeleted;
}
