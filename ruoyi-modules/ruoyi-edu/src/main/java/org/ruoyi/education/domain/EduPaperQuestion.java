package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 试卷题目关联 edu_paper_question
 */
@Data
@TableName("edu_paper_question")
public class EduPaperQuestion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 试卷ID */
    private Long paperId;

    /** 题目ID */
    private Long questionId;

    /** 序号 */
    private Integer sortOrder;

    /** 分值 */
    private BigDecimal score;
}
