package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.compile.JudgeService;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.EduHomework;
import org.ruoyi.education.domain.EduJudgeCase;
import org.ruoyi.education.domain.bo.EduCodeSubmitBo;
import org.ruoyi.education.domain.bo.EduHomeworkBo;
import org.ruoyi.education.domain.bo.EduReviewBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.domain.vo.EduHomeworkVo;
import org.ruoyi.education.mapper.EduHomeworkMapper;
import org.ruoyi.education.mapper.EduJudgeCaseMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduHomeworkService;
import org.ruoyi.education.service.IEduMessageService;
import org.ruoyi.education.service.IEduSubmissionService;
import org.ruoyi.system.domain.EduCourse;
import org.ruoyi.system.domain.SysUser;
import org.ruoyi.system.mapper.EduCourseMapper;
import org.ruoyi.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class EduHomeworkServiceImpl extends ServiceImpl<EduHomeworkMapper, EduHomework>
    implements IEduHomeworkService {

    private final EduJudgeCaseMapper judgeCaseMapper;
    private final org.ruoyi.education.mapper.EduCodeSubmissionMapper submissionMapper;
    private final JudgeService judgeService;
    private final IEduEnrollmentService enrollmentService;
    private final IEduSubmissionService submissionService;
    private final IEduMessageService messageService;
    private final EduCourseMapper courseMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public TableDataInfo<EduHomeworkVo> queryPageList(EduHomeworkBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<EduHomework> lqw = buildQueryWrapper(bo);
        Page<EduHomeworkVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    private LambdaQueryWrapper<EduHomework> buildQueryWrapper(EduHomeworkBo bo) {
        LambdaQueryWrapper<EduHomework> lqw = Wrappers.lambdaQuery(EduHomework.class);
        lqw.eq(bo.getCourseId() != null, EduHomework::getCourseId, bo.getCourseId());
        lqw.like(StringUtils.isNotBlank(bo.getTitle()), EduHomework::getTitle, bo.getTitle());
        lqw.eq(bo.getStatus() != null, EduHomework::getStatus, bo.getStatus());
        lqw.orderByDesc(EduHomework::getId);
        return lqw;
    }

    @Override
    public EduHomeworkVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public Boolean insertByBo(EduHomeworkBo bo) {
        EduHomework add = MapstructUtils.convert(bo, EduHomework.class);
        if (add.getStatus() == null) {
            add.setStatus(EduConstants.STATUS_DRAFT);
        }
        return baseMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(EduHomeworkBo bo) {
        EduHomework update = MapstructUtils.convert(bo, EduHomework.class);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    public Boolean deleteWithValidByIds(List<Long> ids) {
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean publish(Long id) {
        EduHomework homework = baseMapper.selectById(id);
        if (homework == null) {
            throw new ServiceException("作业不存在");
        }
        homework.setStatus(EduConstants.STATUS_PUBLISHED);
        if (homework.getStartTime() == null) {
            homework.setStartTime(new Date());
        }
        boolean ok = baseMapper.updateById(homework) > 0;
        if (ok) {
            messageService.syncHomeworkPublished(homework.getId(), homework.getCourseId(),
                homework.getTitle(), homework.getDeadline());
        }
        return ok;
    }

    @Override
    public TableDataInfo<EduCodeSubmissionVo> submissions(Long homeworkId, PageQuery pageQuery) {
        return submissionService.pageByBiz(Integer.valueOf(EduConstants.SUBMIT_HOMEWORK), homeworkId, null, pageQuery);
    }

    @Override
    public Boolean review(EduReviewBo bo) {
        return submissionService.review(bo);
    }

    @Override
    public List<Map<String, Object>> myList(Long courseId) {
        Long userId = LoginHelper.getUserId();
        List<Long> courseIds = courseId != null ? List.of(courseId) : enrollmentService.myCourseIds();
        if (courseIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<EduHomework> homeworkList = baseMapper.selectList(Wrappers.lambdaQuery(EduHomework.class)
            .in(EduHomework::getCourseId, courseIds)
            .eq(EduHomework::getStatus, EduConstants.STATUS_PUBLISHED)
            .orderByDesc(EduHomework::getId));

        Map<Long, EduCourse> courseMap = courseMapper.selectByIds(courseIds).stream()
            .collect(Collectors.toMap(EduCourse::getId, Function.identity(), (a, b) -> a));
        java.util.Set<Long> creatorIds = homeworkList.stream().map(EduHomework::getCreateBy)
            .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> teacherNameMap = creatorIds.isEmpty() ? Map.of()
            : sysUserMapper.selectByIds(creatorIds).stream()
                .collect(Collectors.toMap(SysUser::getUserId, SysUser::getNickName, (a, b) -> a));

        List<Map<String, Object>> result = new ArrayList<>();
        for (EduHomework homework : homeworkList) {
            EduCourse course = courseMap.get(homework.getCourseId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", homework.getId());
            item.put("courseId", homework.getCourseId());
            item.put("courseName", course != null ? course.getCourseName() : null);
            item.put("teacherName", homework.getCreateBy() != null
                ? teacherNameMap.getOrDefault(homework.getCreateBy(),
                    course != null ? course.getTeacher() : null)
                : (course != null ? course.getTeacher() : null));
            item.put("title", homework.getTitle());
            item.put("description", homework.getDescription());
            item.put("starterCode", homework.getStarterCode());
            item.put("attachmentIds", homework.getAttachmentIds());
            item.put("startTime", homework.getStartTime());
            item.put("deadline", homework.getDeadline());
            item.put("createTime", homework.getCreateTime());
            List<EduCodeSubmission> mine = submissionService.listOfUserBiz(
                userId, Integer.valueOf(EduConstants.SUBMIT_HOMEWORK), homework.getId());
            item.put("submitted", !mine.isEmpty());
            item.put("attemptCount", mine.size());
            item.put("bestScore", mine.stream()
                .map(s -> effectiveScore(s))
                .filter(java.util.Objects::nonNull)
                .max(BigDecimal::compareTo).orElse(null));
            item.put("latestStatus", mine.isEmpty() ? null : mine.get(0).getStatus());
            item.put("reviewed", mine.stream().anyMatch(
                s -> EduConstants.SUBMIT_STATUS_REVIEWED.equals(s.getStatus())));
            result.add(item);
        }
        return result;
    }

    @Override
    public EduCodeSubmissionVo submit(EduCodeSubmitBo bo) {
        EduHomework homework = baseMapper.selectById(bo.getBizId());
        if (homework == null || !EduConstants.STATUS_PUBLISHED.equals(homework.getStatus())) {
            throw new ServiceException("作业不存在或未发布");
        }
        if (!homework.getCourseId().equals(bo.getCourseId())) {
            throw new ServiceException("作业与课程不匹配");
        }
        enrollmentService.checkEnrolled(bo.getCourseId());
        if (homework.getDeadline() != null && new Date().after(homework.getDeadline())) {
            throw new ServiceException("已超过作业截止时间，无法提交");
        }

        EduCodeSubmission submission = new EduCodeSubmission();
        submission.setUserId(LoginHelper.getUserId());
        submission.setCourseId(bo.getCourseId());
        submission.setBizType(Integer.valueOf(EduConstants.SUBMIT_HOMEWORK));
        submission.setBizId(homework.getId());
        submission.setCode(bo.getCode());
        submission.setLanguage(StringUtils.defaultIfBlank(homework.getLanguage(), "c"));
        submission.setAttachmentIds(bo.getAttachmentIds());
        submission.setStatus(EduConstants.SUBMIT_STATUS_PENDING);
        submission.setSubmitTime(new Date());

        List<EduJudgeCase> cases = judgeCaseMapper.selectList(Wrappers.lambdaQuery(EduJudgeCase.class)
            .eq(EduJudgeCase::getBizType, Integer.valueOf(EduConstants.CASE_HOMEWORK))
            .eq(EduJudgeCase::getBizId, homework.getId())
            .eq(EduJudgeCase::getStatus, 1)
            .orderByAsc(EduJudgeCase::getSortOrder));
        judgeService.judge(submission, cases, homework.getTitle(), homework.getDescription());
        submissionMapper.insert(submission);
        return MapstructUtils.convert(submission, EduCodeSubmissionVo.class);
    }

    @Override
    public List<EduCodeSubmissionVo> mySubmissions(Long homeworkId) {
        Long userId = LoginHelper.getUserId();
        List<EduCodeSubmission> list = submissionService.listOfUserBiz(
            userId, Integer.valueOf(EduConstants.SUBMIT_HOMEWORK), homeworkId);
        list.forEach(s -> s.setUserId(userId));
        return list.stream()
            .map(s -> MapstructUtils.convert(s, EduCodeSubmissionVo.class))
            .toList();
    }

    private BigDecimal effectiveScore(EduCodeSubmission s) {
        return s.getTeacherScore() != null ? s.getTeacherScore() : s.getFinalScore();
    }
}
