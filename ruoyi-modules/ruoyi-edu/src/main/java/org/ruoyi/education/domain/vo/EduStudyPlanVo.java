package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

/** 自主学习计划视图 */
@Data
public class EduStudyPlanVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long studentId;
    private Long courseId;
    private String title;
    private String targetDesc;
    private LocalDate planStart;
    private LocalDate planEnd;
    /** 0进行中 1已完成 2已搁置 */
    private Integer status;
    private Integer reviewCount;
    private Date createTime;
}
