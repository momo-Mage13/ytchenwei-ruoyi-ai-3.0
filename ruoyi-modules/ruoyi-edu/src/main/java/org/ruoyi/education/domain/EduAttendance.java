package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDate;

/**
 * 课堂出勤对象 edu_attendance
 * <p>状态：1出勤 2迟到 3请假 4旷课 5未记录</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_attendance")
public class EduAttendance extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 学生ID（edu_student.id） */
    private Long studentId;

    /** 课程ID */
    private Long courseId;

    /** 考勤日期 */
    private LocalDate attendDate;

    /** 状态 */
    private Integer status;

    /** 备注 */
    private String remark;
}
