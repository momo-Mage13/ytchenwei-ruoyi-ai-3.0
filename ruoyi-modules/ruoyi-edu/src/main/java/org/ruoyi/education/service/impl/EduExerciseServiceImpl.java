package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.core.collection.CollUtil;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.compile.JudgeService;
import org.ruoyi.education.domain.EduAnswerRecord;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.EduJudgeCase;
import org.ruoyi.education.domain.EduQuestion;
import org.ruoyi.education.domain.bo.EduAnswerBo;
import org.ruoyi.education.domain.bo.EduCodeSubmitBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.domain.vo.EduQuestionVo;
import org.ruoyi.education.mapper.EduAnswerRecordMapper;
import org.ruoyi.education.mapper.EduCodeSubmissionMapper;
import org.ruoyi.education.mapper.EduJudgeCaseMapper;
import org.ruoyi.education.mapper.EduQuestionMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduExerciseService;
import org.ruoyi.education.service.IEduReviewItemService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class EduExerciseServiceImpl implements IEduExerciseService {

    private final EduQuestionMapper questionMapper;
    private final EduJudgeCaseMapper judgeCaseMapper;
    private final EduCodeSubmissionMapper submissionMapper;
    private final EduAnswerRecordMapper answerRecordMapper;
    private final IEduEnrollmentService enrollmentService;
    private final IEduReviewItemService reviewItemService;
    private final JudgeService judgeService;

    @Override
    public List<EduQuestionVo> practiceList(Long courseId, Long knowledgePointId, Integer type) {
        if (courseId == null) {
            List<Long> courseIds = enrollmentService.myCourseIds();
            if (courseIds.isEmpty()) {
                throw new ServiceException("你尚未选修任何课程");
            }
        } else {
            enrollmentService.checkEnrolled(courseId);
        }
        LambdaQueryWrapper<EduQuestion> lqw = Wrappers.lambdaQuery(EduQuestion.class)
            .eq(EduQuestion::getStatus, 1)
            .eq(courseId != null, EduQuestion::getCourseId, courseId)
            .in(courseId == null, EduQuestion::getCourseId, enrollmentService.myCourseIds())
            .eq(type != null, EduQuestion::getType, type)
            .apply(knowledgePointId != null, "FIND_IN_SET({0}, knowledge_points)", knowledgePointId)
            .orderByAsc(EduQuestion::getDifficulty)
            .orderByAsc(EduQuestion::getId);
        List<EduQuestionVo> list = questionMapper.selectVoList(lqw);
        // 学生端隐藏答案与解析（作答后由answer接口返回）
        list.forEach(q -> {
            q.setAnswer(null);
            q.setAnalysis(null);
        });
        return list;
    }

    @Override
    public Map<String, Object> answer(EduAnswerBo bo) {
        EduQuestion question = questionMapper.selectById(bo.getQuestionId());
        if (question == null || question.getStatus() == null || question.getStatus() != 1) {
            throw new ServiceException("题目不存在或已停用");
        }
        enrollmentService.checkEnrolled(question.getCourseId());
        boolean correct = question.getAnswer() != null
            && question.getAnswer().trim().equalsIgnoreCase(bo.getAnswer().trim());

        EduAnswerRecord record = new EduAnswerRecord();
        record.setUserId(LoginHelper.getUserId());
        record.setCourseId(question.getCourseId());
        record.setQuestionId(question.getId());
        record.setAnswer(bo.getAnswer());
        record.setIsCorrect(correct ? 1 : 0);
        record.setScore(correct ? BigDecimal.valueOf(100) : BigDecimal.ZERO);
        record.setAnswerTime(new Date());
        answerRecordMapper.insert(record);
        if (!correct) {
            reviewItemService.autoArchive(question.getCourseId(), "question",
                question.getId(), firstKnowledgePointId(question.getKnowledgePoints()),
                bo.getAnswer(), question.getAnswer(), question.getAnalysis());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("correct", correct);
        result.put("answer", question.getAnswer());
        result.put("analysis", question.getAnalysis());
        return result;
    }

    @Override
    public EduCodeSubmissionVo submit(EduCodeSubmitBo bo) {
        EduQuestion question = questionMapper.selectById(bo.getBizId());
        if (question == null || question.getType() == null || question.getType() != 2) {
            throw new ServiceException("编程题不存在");
        }
        if (!question.getCourseId().equals(bo.getCourseId())) {
            throw new ServiceException("题目与课程不匹配");
        }
        enrollmentService.checkEnrolled(bo.getCourseId());

        EduCodeSubmission submission = baseSubmission(bo);
        submission.setLanguage(question.getLanguage() == null || question.getLanguage().isBlank()
            ? "c" : question.getLanguage());
        List<EduJudgeCase> cases = judgeCaseMapper.selectList(
            Wrappers.lambdaQuery(EduJudgeCase.class)
                .eq(EduJudgeCase::getBizType, Integer.valueOf(EduConstants.CASE_EXERCISE))
                .eq(EduJudgeCase::getBizId, question.getId())
                .eq(EduJudgeCase::getStatus, 1)
                .orderByAsc(EduJudgeCase::getSortOrder));
        judgeService.judge(submission, cases, question.getTitle(), question.getTitle());
        submissionMapper.insert(submission);
        boolean passed = submission.getObjectiveScore() != null
            && submission.getObjectiveScore().compareTo(BigDecimal.valueOf(100)) >= 0;
        if (!passed) {
            reviewItemService.autoArchive(question.getCourseId(), sourceTypeOf(bo.getBizType()),
                question.getId(), firstKnowledgePointId(question.getKnowledgePoints()),
                bo.getCode(), null, "编程题未通过全部测试用例");
        }
        return MapstructUtils.convert(submission, EduCodeSubmissionVo.class);
    }

    @Override
    public TableDataInfo<EduCodeSubmissionVo> myRecords(PageQuery pageQuery) {
        Page<EduCodeSubmissionVo> page = submissionMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduCodeSubmission.class)
                .eq(EduCodeSubmission::getUserId, LoginHelper.getUserId())
                .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_EXERCISE))
                .orderByDesc(EduCodeSubmission::getSubmitTime));
        page.getRecords().forEach(this::fillBizName);
        return TableDataInfo.build(page);
    }

    @Override
    public Map<String, Object> myStats() {
        Long userId = LoginHelper.getUserId();
        Map<String, Object> stats = new LinkedHashMap<>();
        List<EduCodeSubmission> submissions = submissionMapper.selectList(
            Wrappers.lambdaQuery(EduCodeSubmission.class)
                .eq(EduCodeSubmission::getUserId, userId)
                .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_EXERCISE)));
        stats.put("codeSubmissions", submissions.size());
        stats.put("codePassed", submissions.stream()
            .filter(s -> s.getObjectiveScore() != null
                && s.getObjectiveScore().compareTo(BigDecimal.valueOf(100)) >= 0).count());
        List<EduAnswerRecord> answers = answerRecordMapper.selectList(
            Wrappers.lambdaQuery(EduAnswerRecord.class).eq(EduAnswerRecord::getUserId, userId));
        stats.put("choiceAnswers", answers.size());
        stats.put("choiceCorrect", answers.stream().filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 1).count());
        if (!answers.isEmpty()) {
            stats.put("choiceCorrectRate", BigDecimal.valueOf(
                    answers.stream().filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 1).count() * 100.0
                        / answers.size())
                .setScale(1, RoundingMode.HALF_UP));
        }
        return stats;
    }

    private EduCodeSubmission baseSubmission(EduCodeSubmitBo bo) {
        EduCodeSubmission submission = new EduCodeSubmission();
        submission.setUserId(LoginHelper.getUserId());
        submission.setCourseId(bo.getCourseId());
        submission.setBizType(bo.getBizType());
        submission.setBizId(bo.getBizId());
        submission.setCode(bo.getCode());
        submission.setLanguage("c");
        submission.setStatus(EduConstants.SUBMIT_STATUS_PENDING);
        submission.setSubmitTime(new Date());
        return submission;
    }

    /**
     * 取题目关联的第一个知识点ID（knowledge_points 为逗号分隔字符串）
     */
    private Long firstKnowledgePointId(String knowledgePoints) {
        if (knowledgePoints == null || knowledgePoints.isBlank()) {
            return null;
        }
        String first = knowledgePoints.split(",")[0].trim();
        try {
            return Long.valueOf(first);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 提交业务类型 → 复盘来源类型
     */
    private String sourceTypeOf(Integer bizType) {
        if (bizType == null) {
            return "question";
        }
        String type = String.valueOf(bizType);
        if (EduConstants.SUBMIT_TRAINING.equals(type)) {
            return "training";
        }
        if (EduConstants.SUBMIT_HOMEWORK.equals(type)) {
            return "homework";
        }
        return "question";
    }

    private void fillBizName(EduCodeSubmissionVo vo) {        if (vo.getBizId() == null) {
            return;
        }
        EduQuestion question = questionMapper.selectById(vo.getBizId());
        if (question != null) {
            vo.setBizName(question.getTitle());
        }
    }
}
