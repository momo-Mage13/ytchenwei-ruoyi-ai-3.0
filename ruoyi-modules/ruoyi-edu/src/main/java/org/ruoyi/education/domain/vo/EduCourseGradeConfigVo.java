package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduCourseGradeConfig;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 课程成绩权重配置视图对象
 */
@Data
@AutoMapper(target = EduCourseGradeConfig.class)
public class EduCourseGradeConfigVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long courseId;

    private BigDecimal homeworkWeight;

    private BigDecimal trainingWeight;

    private BigDecimal practiceWeight;

    private Date updateTime;
}
