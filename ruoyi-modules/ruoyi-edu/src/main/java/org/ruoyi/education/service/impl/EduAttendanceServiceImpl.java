package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.education.domain.EduAttendance;
import org.ruoyi.education.domain.vo.EduAttendanceVo;
import org.ruoyi.education.mapper.EduAttendanceMapper;
import org.ruoyi.education.service.IEduAttendanceService;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.system.domain.EduStudent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 课堂出勤 Service 业务层处理
 * <p>状态：1出勤 2迟到 3请假 4旷课 5未记录</p>
 */
@RequiredArgsConstructor
@Service
public class EduAttendanceServiceImpl implements IEduAttendanceService {

    private final EduAttendanceMapper baseMapper;
    private final IEduEnrollmentService enrollmentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean launch(Long courseId, LocalDate date) {
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        if (students.isEmpty()) {
            throw new ServiceException("该课程暂无学生，无法发起考勤");
        }
        int inserted = 0;
        for (EduStudent student : students) {
            Long exists = baseMapper.selectCount(
                Wrappers.lambdaQuery(EduAttendance.class)
                    .eq(EduAttendance::getStudentId, student.getId())
                    .eq(EduAttendance::getCourseId, courseId)
                    .eq(EduAttendance::getAttendDate, date));
            if (exists != null && exists > 0) {
                continue;
            }
            EduAttendance attendance = new EduAttendance();
            attendance.setStudentId(student.getId());
            attendance.setCourseId(courseId);
            attendance.setAttendDate(date);
            attendance.setStatus(5);
            baseMapper.insert(attendance);
            inserted++;
        }
        return inserted >= 0;
    }

    @Override
    public List<EduAttendanceVo> listByDate(Long courseId, LocalDate date) {
        List<EduAttendance> records = baseMapper.selectList(
            Wrappers.lambdaQuery(EduAttendance.class)
                .eq(EduAttendance::getCourseId, courseId)
                .eq(EduAttendance::getAttendDate, date)
                .orderByAsc(EduAttendance::getStudentId));
        Map<Long, EduStudent> studentMap = enrollmentService.courseStudents(courseId).stream()
            .collect(Collectors.toMap(EduStudent::getId, Function.identity(), (a, b) -> a));
        List<EduAttendanceVo> result = new ArrayList<>();
        for (EduAttendance record : records) {
            EduAttendanceVo vo = new EduAttendanceVo();
            vo.setId(record.getId());
            vo.setStudentId(record.getStudentId());
            vo.setCourseId(record.getCourseId());
            vo.setAttendDate(record.getAttendDate());
            vo.setStatus(record.getStatus());
            vo.setRemark(record.getRemark());
            EduStudent student = studentMap.get(record.getStudentId());
            if (student != null) {
                vo.setUserId(student.getUserId());
                vo.setStudentName(student.getName());
                vo.setStudentNo(student.getStudentNo());
                vo.setClazz(student.getClazz());
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateStatus(Long id, Integer status, String remark) {
        EduAttendance record = baseMapper.selectById(id);
        if (record == null) {
            throw new ServiceException("考勤记录不存在");
        }
        if (status != null) {
            record.setStatus(status);
        }
        record.setRemark(remark);
        return baseMapper.updateById(record) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean checkin(Long courseId) {
        Long studentId = enrollmentService.myStudentId();
        if (studentId == null) {
            throw new ServiceException("未绑定学生身份");
        }
        LocalDate today = LocalDate.now();
        EduAttendance record = baseMapper.selectOne(
            Wrappers.lambdaQuery(EduAttendance.class)
                .eq(EduAttendance::getStudentId, studentId)
                .eq(EduAttendance::getCourseId, courseId)
                .eq(EduAttendance::getAttendDate, today)
                .last("limit 1"));
        if (record == null) {
            throw new ServiceException("教师尚未发起今日考勤");
        }
        if (Objects.equals(record.getStatus(), 1)) {
            return true;
        }
        record.setStatus(1);
        return baseMapper.updateById(record) > 0;
    }

    @Override
    public List<EduAttendanceVo> myRecords(Long courseId) {
        Long studentId = enrollmentService.myStudentId();
        if (studentId == null) {
            return List.of();
        }
        List<EduAttendance> records = baseMapper.selectList(
            Wrappers.lambdaQuery(EduAttendance.class)
                .eq(EduAttendance::getStudentId, studentId)
                .eq(courseId != null, EduAttendance::getCourseId, courseId)
                .orderByDesc(EduAttendance::getAttendDate));
        return records.stream().map(record -> {
            EduAttendanceVo vo = new EduAttendanceVo();
            vo.setId(record.getId());
            vo.setStudentId(record.getStudentId());
            vo.setCourseId(record.getCourseId());
            vo.setAttendDate(record.getAttendDate());
            vo.setStatus(record.getStatus());
            vo.setRemark(record.getRemark());
            return vo;
        }).toList();
    }

    @Override
    public Map<String, Object> stats(Long courseId) {
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        List<EduAttendance> records = baseMapper.selectList(
            Wrappers.lambdaQuery(EduAttendance.class).eq(EduAttendance::getCourseId, courseId));
        long attended = records.stream()
            .filter(r -> Objects.equals(r.getStatus(), 1) || Objects.equals(r.getStatus(), 2)).count();
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("studentCount", students.size());
        stats.put("recordCount", records.size());
        stats.put("attendedCount", attended);
        stats.put("attendRate", records.isEmpty() ? null
            : Math.round(attended * 1000.0 / records.size()) / 10.0);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        byStatus.put("normal", records.stream().filter(r -> Objects.equals(r.getStatus(), 1)).count());
        byStatus.put("late", records.stream().filter(r -> Objects.equals(r.getStatus(), 2)).count());
        byStatus.put("leave", records.stream().filter(r -> Objects.equals(r.getStatus(), 3)).count());
        byStatus.put("absent", records.stream().filter(r -> Objects.equals(r.getStatus(), 4)).count());
        byStatus.put("unrecorded", records.stream().filter(r -> Objects.equals(r.getStatus(), 5)).count());
        stats.put("byStatus", byStatus);
        stats.put("currentUserId", LoginHelper.getUserId());
        return stats;
    }
}
