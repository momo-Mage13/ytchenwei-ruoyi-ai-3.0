package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.util.Date;

/**
 * 课程项目 edu_project
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_project")
public class EduProject extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long courseId;

    private Long teacherId;

    private String name;

    private String description;

    private String requirement;

    private Date startTime;

    private Date deadline;

    /** 0招募 1进行中 2已结项 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;
}
