package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduAttendance;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 课堂出勤视图对象 edu_attendance
 */
@Data
@AutoMapper(target = EduAttendance.class)
public class EduAttendanceVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 学生ID（edu_student.id） */
    private Long studentId;

    /** 学生用户ID */
    private Long userId;

    /** 学生姓名 */
    private String studentName;

    /** 学号 */
    private String studentNo;

    /** 班级 */
    private String clazz;

    /** 课程ID */
    private Long courseId;

    /** 考勤日期 */
    private LocalDate attendDate;

    /** 状态 */
    private Integer status;

    /** 备注 */
    private String remark;
}
