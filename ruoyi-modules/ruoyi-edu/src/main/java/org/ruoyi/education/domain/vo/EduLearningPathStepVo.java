package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduLearningPathStep;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 学习计划步骤视图对象（含关联活动名称便于前端跳转）
 */
@Data
@AutoMapper(target = EduLearningPathStep.class)
public class EduLearningPathStepVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long pathId;

    private Integer stepNo;

    private String title;

    private Integer activityType;

    private Long activityId;

    /** 关联活动名称（服务层填充） */
    private String activityName;

    private Integer autoSync;

    private Integer status;

    private Date completedTime;
}
