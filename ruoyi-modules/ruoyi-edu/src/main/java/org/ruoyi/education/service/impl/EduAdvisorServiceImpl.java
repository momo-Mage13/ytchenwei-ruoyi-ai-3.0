package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.domain.EduAttendance;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.EduHomework;
import org.ruoyi.education.domain.EduReviewItem;
import org.ruoyi.education.domain.EduRiskFlag;
import org.ruoyi.education.domain.EduAdvisorStudent;
import org.ruoyi.education.domain.vo.EduRiskFlagVo;
import org.ruoyi.education.mapper.EduAttendanceMapper;
import org.ruoyi.education.mapper.EduCodeSubmissionMapper;
import org.ruoyi.education.mapper.EduHomeworkMapper;
import org.ruoyi.education.mapper.EduReviewItemMapper;
import org.ruoyi.education.mapper.EduAdvisorStudentMapper;
import org.ruoyi.education.mapper.EduRiskFlagMapper;
import org.ruoyi.education.service.IEduAdvisorService;
import org.ruoyi.education.service.IEduAnalyticsService;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.system.domain.EduCourse;
import org.ruoyi.system.domain.EduStudent;
import org.ruoyi.system.domain.SysUser;
import org.ruoyi.system.mapper.EduCourseMapper;
import org.ruoyi.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 导师学业关注与督导总览 */
@RequiredArgsConstructor
@Service
public class EduAdvisorServiceImpl implements IEduAdvisorService {

    private final EduAdvisorStudentMapper advisorMapper;
    private final EduRiskFlagMapper riskMapper;
    private final EduAttendanceMapper attendanceMapper;
    private final EduHomeworkMapper homeworkMapper;
    private final EduCodeSubmissionMapper submissionMapper;
    private final EduReviewItemMapper reviewItemMapper;
    private final EduCourseMapper courseMapper;
    private final SysUserMapper sysUserMapper;
    private final IEduEnrollmentService enrollmentService;
    private final IEduAnalyticsService analyticsService;

    @Override
    public List<Map<String, Object>> myStudents() {
        List<EduAdvisorStudent> relations = advisorMapper.selectList(
            Wrappers.lambdaQuery(EduAdvisorStudent.class)
                .eq(EduAdvisorStudent::getAdvisorId, LoginHelper.getUserId())
                .eq(EduAdvisorStudent::getStatus, 0));
        List<Map<String, Object>> result = new ArrayList<>();
        for (EduAdvisorStudent r : relations) {
            result.add(studentSummary(r.getStudentId()));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean assign(List<Long> studentIds, String relationType) {
        Long me = LoginHelper.getUserId();
        for (Long sid : studentIds) {
            Long exists = advisorMapper.selectCount(
                Wrappers.lambdaQuery(EduAdvisorStudent.class)
                    .eq(EduAdvisorStudent::getAdvisorId, me)
                    .eq(EduAdvisorStudent::getStudentId, sid)
                    .eq(EduAdvisorStudent::getStatus, 0));
            if (exists != null && exists > 0) {
                continue;
            }
            EduAdvisorStudent rel = new EduAdvisorStudent();
            rel.setAdvisorId(me);
            rel.setStudentId(sid);
            rel.setRelationType(relationType == null ? "advisor" : relationType);
            rel.setAssignTime(new Date());
            rel.setStatus(0);
            advisorMapper.insert(rel);
        }
        return true;
    }

    @Override
    public Boolean unassign(Long studentId) {
        EduAdvisorStudent rel = advisorMapper.selectOne(
            Wrappers.lambdaQuery(EduAdvisorStudent.class)
                .eq(EduAdvisorStudent::getAdvisorId, LoginHelper.getUserId())
                .eq(EduAdvisorStudent::getStudentId, studentId)
                .eq(EduAdvisorStudent::getStatus, 0));
        if (rel == null) {
            throw new ServiceException("指导关系不存在");
        }
        rel.setStatus(1);
        return advisorMapper.updateById(rel) > 0;
    }

    @Override
    public Map<String, Object> studentDetail(Long studentId) {
        Map<String, Object> data = studentSummary(studentId);
        List<Map<String, Object>> risks = new ArrayList<>();
        for (EduRiskFlag f : riskMapper.selectList(
            Wrappers.lambdaQuery(EduRiskFlag.class).eq(EduRiskFlag::getStudentId, studentId))) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", f.getId());
            row.put("courseId", f.getCourseId());
            row.put("riskType", f.getRiskType());
            row.put("level", f.getLevel());
            row.put("detail", f.getDetail());
            row.put("status", f.getStatus());
            row.put("detectedTime", f.getDetectedTime());
            risks.add(row);
        }
        data.put("risks", risks);
        return data;
    }

    @Override
    public List<Map<String, Object>> overview() {
        List<EduCourse> courses = courseMapper.selectList(
            Wrappers.lambdaQuery(EduCourse.class).eq(EduCourse::getIsDeleted, 0));
        List<Map<String, Object>> result = new ArrayList<>();
        for (EduCourse c : courses) {
            List<EduStudent> students = enrollmentService.courseStudents(c.getId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("courseId", c.getId());
            row.put("courseName", c.getCourseName());
            row.put("teacher", c.getTeacher());
            row.put("studentCount", students.size());
            Long absent = attendanceMapper.selectCount(
                Wrappers.lambdaQuery(EduAttendance.class)
                    .eq(EduAttendance::getCourseId, c.getId())
                    .eq(EduAttendance::getStatus, 4));
            row.put("absentCount", absent == null ? 0 : absent);
            Long openRisks = riskMapper.selectCount(
                Wrappers.lambdaQuery(EduRiskFlag.class)
                    .eq(EduRiskFlag::getCourseId, c.getId())
                    .in(EduRiskFlag::getStatus, 0, 1));
            row.put("riskCount", openRisks == null ? 0 : openRisks);
            Long pending = reviewItemMapper.selectCount(
                Wrappers.lambdaQuery(EduReviewItem.class)
                    .eq(EduReviewItem::getCourseId, c.getId())
                    .eq(EduReviewItem::getStatus, 0));
            row.put("pendingReviewCount", pending == null ? 0 : pending);
            try {
                Map<String, Object> quality = analyticsService.courseQuality(c.getId());
                row.put("quality", quality);
            } catch (Exception e) {
                row.put("quality", null);
            }
            result.add(row);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer detectRisks() {
        int created = 0;
        List<EduCourse> courses = courseMapper.selectList(
            Wrappers.lambdaQuery(EduCourse.class).eq(EduCourse::getIsDeleted, 0));
        Date now = new Date();
        for (EduCourse c : courses) {
            for (EduStudent s : enrollmentService.courseStudents(c.getId())) {
                if (s.getUserId() == null) {
                    continue;
                }
                // 缺勤：旷课 >= 3 次
                Long absent = attendanceMapper.selectCount(
                    Wrappers.lambdaQuery(EduAttendance.class)
                        .eq(EduAttendance::getCourseId, c.getId())
                        .eq(EduAttendance::getStudentId, s.getUserId())
                        .eq(EduAttendance::getStatus, 4));
                if (absent != null && absent >= 3) {
                    created += insertRisk(s.getUserId(), c.getId(), "absent", 2,
                        "本课程累计旷课 " + absent + " 次", now);
                }
                // 迟交：已截止作业未提交
                List<EduHomework> homework = homeworkMapper.selectList(
                    Wrappers.lambdaQuery(EduHomework.class)
                        .eq(EduHomework::getCourseId, c.getId())
                        .eq(EduHomework::getStatus, EduConstants.STATUS_PUBLISHED)
                        .isNotNull(EduHomework::getDeadline)
                        .lt(EduHomework::getDeadline, now));
                int missing = 0;
                for (EduHomework h : homework) {
                    Long submitted = submissionMapper.selectCount(
                        Wrappers.lambdaQuery(EduCodeSubmission.class)
                            .eq(EduCodeSubmission::getUserId, s.getUserId())
                            .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_HOMEWORK))
                            .eq(EduCodeSubmission::getBizId, h.getId()));
                    if (submitted == null || submitted == 0) {
                        missing++;
                    }
                }
                if (missing >= 2) {
                    created += insertRisk(s.getUserId(), c.getId(), "late", 1,
                        "有 " + missing + " 次作业截止后未提交", now);
                }
                // 挂科风险：未掌握复盘项 >= 10
                Long pending = reviewItemMapper.selectCount(
                    Wrappers.lambdaQuery(EduReviewItem.class)
                        .eq(EduReviewItem::getStudentId, s.getUserId())
                        .eq(EduReviewItem::getCourseId, c.getId())
                        .eq(EduReviewItem::getStatus, 0));
                if (pending != null && pending >= 10) {
                    created += insertRisk(s.getUserId(), c.getId(), "fail", 3,
                        "仍有 " + pending + " 个错题未掌握", now);
                }
            }
        }
        return created;
    }

    @Override
    public TableDataInfo<EduRiskFlagVo> risks(Integer status, PageQuery pageQuery) {
        Page<EduRiskFlagVo> page = riskMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduRiskFlag.class)
                .eq(status != null, EduRiskFlag::getStatus, status)
                .orderByDesc(EduRiskFlag::getLevel)
                .orderByDesc(EduRiskFlag::getDetectedTime));
        Set<Long> studentIds = page.getRecords().stream()
            .map(EduRiskFlagVo::getStudentId).collect(Collectors.toSet());
        Map<Long, String> names = studentIds.isEmpty() ? Map.of()
            : sysUserMapper.selectByIds(studentIds).stream()
                .collect(Collectors.toMap(SysUser::getUserId, SysUser::getNickName, (a, b) -> a));
        Set<Long> courseIds = page.getRecords().stream()
            .map(EduRiskFlagVo::getCourseId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> courseNames = courseIds.isEmpty() ? Map.of()
            : courseMapper.selectByIds(courseIds).stream()
                .collect(Collectors.toMap(EduCourse::getId, EduCourse::getCourseName, (a, b) -> a));
        for (EduRiskFlagVo vo : page.getRecords()) {
            vo.setStudentName(names.getOrDefault(vo.getStudentId(), "学生"));
            vo.setCourseName(courseNames.get(vo.getCourseId()));
        }
        return TableDataInfo.build(page);
    }

    @Override
    public Boolean handleRisk(Long id, Integer status) {
        EduRiskFlag flag = riskMapper.selectById(id);
        if (flag == null) {
            throw new ServiceException("预警记录不存在");
        }
        flag.setStatus(status);
        return riskMapper.updateById(flag) > 0;
    }

    // ================= 私有 =================

    private int insertRisk(Long studentId, Long courseId, String type, int level, String detail, Date now) {
        Long exists = riskMapper.selectCount(
            Wrappers.lambdaQuery(EduRiskFlag.class)
                .eq(EduRiskFlag::getStudentId, studentId)
                .eq(EduRiskFlag::getCourseId, courseId)
                .eq(EduRiskFlag::getRiskType, type)
                .eq(EduRiskFlag::getStatus, 0));
        if (exists != null && exists > 0) {
            return 0;
        }
        EduRiskFlag flag = new EduRiskFlag();
        flag.setStudentId(studentId);
        flag.setCourseId(courseId);
        flag.setRiskType(type);
        flag.setLevel(level);
        flag.setDetail(detail);
        flag.setStatus(0);
        flag.setDetectedTime(now);
        riskMapper.insert(flag);
        return 1;
    }

    private Map<String, Object> studentSummary(Long studentId) {
        SysUser user = sysUserMapper.selectById(studentId);
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("studentId", studentId);
        row.put("studentName", user == null ? "学生" : user.getNickName());
        row.put("userName", user == null ? null : user.getUserName());
        Long pending = reviewItemMapper.selectCount(
            Wrappers.lambdaQuery(EduReviewItem.class)
                .eq(EduReviewItem::getStudentId, studentId)
                .eq(EduReviewItem::getStatus, 0));
        row.put("pendingReview", pending == null ? 0 : pending);
        Long openRisks = riskMapper.selectCount(
            Wrappers.lambdaQuery(EduRiskFlag.class)
                .eq(EduRiskFlag::getStudentId, studentId)
                .in(EduRiskFlag::getStatus, 0, 1));
        row.put("riskCount", openRisks == null ? 0 : openRisks);
        List<Long> courseIds = enrollmentService.courseIdsOfStudent(studentId);
        row.put("courseCount", courseIds.size());
        return row;
    }
}
