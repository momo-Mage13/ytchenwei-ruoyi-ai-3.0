package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 阶段复盘记录 edu_plan_review
 */
@Data
@TableName("edu_plan_review")
public class EduPlanReview implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long planId;

    private Long studentId;

    private Long courseId;

    /** 阶段标签，如第 8 周 */
    private String periodLabel;

    private String summary;

    private String achievement;

    private String nextFocus;

    private Date reviewTime;
}
