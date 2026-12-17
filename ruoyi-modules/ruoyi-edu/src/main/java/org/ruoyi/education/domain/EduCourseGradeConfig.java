package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 课程期末成绩权重配置对象 edu_course_grade_config
 */
@Data
@TableName("edu_course_grade_config")
public class EduCourseGradeConfig implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID（唯一） */
    private Long courseId;

    /** 作业权重% */
    private BigDecimal homeworkWeight;

    /** 实训权重% */
    private BigDecimal trainingWeight;

    /** 练习权重% */
    private BigDecimal practiceWeight;

    /** 更新人 */
    private Long updateBy;

    /** 更新时间 */
    private Date updateTime;
}
