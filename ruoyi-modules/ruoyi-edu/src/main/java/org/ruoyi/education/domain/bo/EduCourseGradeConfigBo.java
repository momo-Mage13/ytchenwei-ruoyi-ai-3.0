package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.ruoyi.education.domain.EduCourseGradeConfig;

import java.math.BigDecimal;

/**
 * 课程成绩权重配置业务对象 edu_course_grade_config
 */
@Data
@AutoMapper(target = EduCourseGradeConfig.class, reverseConvertGenerate = false)
public class EduCourseGradeConfigBo {

    @NotNull(message = "课程不能为空")
    private Long courseId;

    @NotNull(message = "作业权重不能为空")
    private BigDecimal homeworkWeight;

    @NotNull(message = "实训权重不能为空")
    private BigDecimal trainingWeight;

    @NotNull(message = "练习权重不能为空")
    private BigDecimal practiceWeight;
}
