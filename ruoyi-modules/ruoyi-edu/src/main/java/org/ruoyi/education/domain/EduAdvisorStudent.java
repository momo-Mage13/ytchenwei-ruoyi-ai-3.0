package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 导师-学生指导关系 edu_advisor_student
 */
@Data
@TableName("edu_advisor_student")
public class EduAdvisorStudent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long advisorId;

    private Long studentId;

    /** advisor / counselor */
    private String relationType;

    private Date assignTime;

    /** 0在导 1已结项 */
    private Integer status;
}
