package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.education.domain.EduEnrollment;
import org.ruoyi.education.mapper.EduEnrollmentMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.system.domain.EduStudent;
import org.ruoyi.system.mapper.EduStudentMapper;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 选课关系与学生身份：sys_user → edu_student(user_id) → edu_enrollment → 课程
 */
@RequiredArgsConstructor
@Service
public class EduEnrollmentServiceImpl implements IEduEnrollmentService {

    private final EduStudentMapper studentMapper;
    private final EduEnrollmentMapper enrollmentMapper;

    @Override
    public Long myStudentId() {
        EduStudent student = studentMapper.selectOne(
            Wrappers.lambdaQuery(EduStudent.class).eq(EduStudent::getUserId, LoginHelper.getUserId()));
        return student == null ? null : student.getId();
    }

    @Override
    public List<Long> myCourseIds() {
        Long studentId = myStudentId();
        if (studentId == null) {
            return Collections.emptyList();
        }
        return enrollmentMapper.selectList(
                Wrappers.lambdaQuery(EduEnrollment.class)
                    .eq(EduEnrollment::getStudentId, studentId)
                    .ne(EduEnrollment::getStatus, "dropped"))
            .stream().map(EduEnrollment::getCourseId).distinct().collect(Collectors.toList());
    }

    @Override
    public List<Long> courseIdsOfStudent(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        EduStudent student = studentMapper.selectOne(
            Wrappers.lambdaQuery(EduStudent.class).eq(EduStudent::getUserId, userId));
        if (student == null) {
            return Collections.emptyList();
        }
        return enrollmentMapper.selectList(
                Wrappers.lambdaQuery(EduEnrollment.class)
                    .eq(EduEnrollment::getStudentId, student.getId())
                    .ne(EduEnrollment::getStatus, "dropped"))
            .stream().map(EduEnrollment::getCourseId).distinct().collect(Collectors.toList());
    }

    @Override
    public void checkEnrolled(Long courseId) {
        if (courseId == null || !myCourseIds().contains(courseId)) {
            throw new ServiceException("你未选修该课程，无法进行此操作");
        }
    }

    @Override
    public List<EduStudent> courseStudents(Long courseId) {
        List<Long> studentIds = enrolledStudentIds(courseId);
        if (studentIds.isEmpty()) {
            return Collections.emptyList();
        }
        return studentMapper.selectByIds(studentIds);
    }

    @Override
    public List<EduStudent> addableStudents(Long courseId) {
        List<Long> enrolled = enrolledStudentIds(courseId);
        List<EduStudent> all = studentMapper.selectList(Wrappers.lambdaQuery(EduStudent.class));
        return all.stream().filter(s -> !enrolled.contains(s.getId())).collect(Collectors.toList());
    }

    @Override
    public void addStudents(Long courseId, List<Long> studentIds) {
        if (studentIds == null || studentIds.isEmpty()) {
            return;
        }
        List<EduEnrollment> existing = enrollmentMapper.selectList(
                Wrappers.lambdaQuery(EduEnrollment.class)
                        .eq(EduEnrollment::getCourseId, courseId)
                        .in(EduEnrollment::getStudentId, studentIds));
        Map<Long, EduEnrollment> existingByStudent = existing.stream()
                .collect(Collectors.toMap(EduEnrollment::getStudentId, e -> e, (a, b) -> a));
        Date now = new Date();
        for (Long studentId : studentIds) {
            EduEnrollment row = existingByStudent.get(studentId);
            if (row != null) {
                row.setStatus("enrolled");
                row.setEnrollTime(now);
                row.setUpdateTime(now);
                enrollmentMapper.updateById(row);
            } else {
                EduEnrollment insert = new EduEnrollment();
                insert.setStudentId(studentId);
                insert.setCourseId(courseId);
                insert.setEnrollTime(now);
                insert.setStatus("enrolled");
                insert.setCreateTime(now);
                insert.setUpdateTime(now);
                enrollmentMapper.insert(insert);
            }
        }
    }

    @Override
    public void removeStudents(Long courseId, List<Long> studentIds) {
        if (studentIds == null || studentIds.isEmpty()) {
            return;
        }
        Date now = new Date();
        List<EduEnrollment> rows = enrollmentMapper.selectList(
                Wrappers.lambdaQuery(EduEnrollment.class)
                        .eq(EduEnrollment::getCourseId, courseId)
                        .in(EduEnrollment::getStudentId, studentIds)
                        .ne(EduEnrollment::getStatus, "dropped"));
        for (EduEnrollment row : rows) {
            row.setStatus("dropped");
            row.setUpdateTime(now);
            enrollmentMapper.updateById(row);
        }
    }

    private List<Long> enrolledStudentIds(Long courseId) {
        return enrollmentMapper.selectList(
                Wrappers.lambdaQuery(EduEnrollment.class)
                    .eq(EduEnrollment::getCourseId, courseId)
                    .ne(EduEnrollment::getStatus, "dropped"))
            .stream().map(EduEnrollment::getStudentId).collect(Collectors.toList());
    }
}
