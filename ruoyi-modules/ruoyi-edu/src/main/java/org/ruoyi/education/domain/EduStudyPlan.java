package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDate;

/**
 * 自主学习计划 edu_study_plan
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_study_plan")
public class EduStudyPlan extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long studentId;

    private Long courseId;

    private String title;

    private String targetDesc;

    private LocalDate planStart;

    private LocalDate planEnd;

    /** 0进行中 1已完成 2已搁置 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;
}
