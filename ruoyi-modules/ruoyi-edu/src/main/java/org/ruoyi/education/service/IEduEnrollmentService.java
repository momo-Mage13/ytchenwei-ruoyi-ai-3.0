package org.ruoyi.education.service;

import org.ruoyi.system.domain.EduStudent;

import java.util.List;

/**
 * 选课关系与学生身份辅助服务（学习档案归属纽带）
 */
public interface IEduEnrollmentService {

    /** 当前登录用户绑定的学生记录ID（未绑定返回null） */
    Long myStudentId();

    /** 当前用户选修的课程ID列表 */
    List<Long> myCourseIds();

    /** 指定学生在修课程ID列表（学业档案用，跨课程聚合） */
    List<Long> courseIdsOfStudent(Long userId);

    /** 校验当前用户已选修指定课程，否则抛异常 */
    void checkEnrolled(Long courseId);

    /** 课程下的学生列表（教师端视图） */
    List<EduStudent> courseStudents(Long courseId);

    /** 可加入课程的学生（全部学生中扣除在修名单） */
    List<EduStudent> addableStudents(Long courseId);

    /** 批量选课（历史退课记录翻回在修，否则新插入选课关系） */
    void addStudents(Long courseId, List<Long> studentIds);

    /** 批量移出课程（置退课状态，保留选课历史） */
    void removeStudents(Long courseId, List<Long> studentIds);
}
