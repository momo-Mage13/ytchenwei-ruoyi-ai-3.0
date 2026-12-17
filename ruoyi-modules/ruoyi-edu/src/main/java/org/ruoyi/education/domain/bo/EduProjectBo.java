package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Date;

/** 课程项目 Bo */
@Data
public class EduProjectBo {

    private Long id;

    @NotNull(message = "课程不能为空")
    private Long courseId;

    @NotBlank(message = "项目名称不能为空")
    private String name;

    private String description;

    private String requirement;

    private Date startTime;

    private Date deadline;

    /** 0招募 1进行中 2已结项 */
    private Integer status;
}
