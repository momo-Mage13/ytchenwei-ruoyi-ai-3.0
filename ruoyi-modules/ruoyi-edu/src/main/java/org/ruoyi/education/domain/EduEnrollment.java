package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 选课关系对象 edu_enrollment（学生↔课程，学习档案的归属纽带）
 */
@Data
@TableName("edu_enrollment")
public class EduEnrollment implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 学生ID（edu_student.id） */
    private Long studentId;

    /** 课程ID */
    private Long courseId;

    /** 选课时间 */
    private Date enrollTime;

    /** 进度（预留） */
    private Integer progress;

    /** 状态（enrolled在修 dropped退课） */
    private String status;

    /** 最近学习时间 */
    private Date lastStudyTime;

    private Date createTime;

    private Date updateTime;
}
