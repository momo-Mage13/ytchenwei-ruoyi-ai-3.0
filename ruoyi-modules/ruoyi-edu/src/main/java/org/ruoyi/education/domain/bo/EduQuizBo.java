package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduQuiz;

import java.util.Date;
import java.util.List;

/**
 * 随堂测验业务对象 edu_quiz
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduQuiz.class, reverseConvertGenerate = false)
public class EduQuizBo extends BaseEntity {

    /** 主键 */
    private Long id;

    /** 课程ID */
    @NotNull(message = "课程ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long courseId;

    /** 测验标题 */
    @NotBlank(message = "测验标题不能为空", groups = {AddGroup.class, EditGroup.class})
    private String title;

    /** 说明 */
    private String description;

    /** 状态 */
    private Integer status;

    /** 建议作答时长（分钟） */
    private Integer duration;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    /** 题目ID列表 */
    @NotEmpty(message = "请至少选择一道题目", groups = {AddGroup.class})
    private List<Long> questionIds;
}
