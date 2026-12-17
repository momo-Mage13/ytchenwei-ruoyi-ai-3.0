package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduQuestion;
import org.ruoyi.education.domain.EduQuiz;
import org.ruoyi.education.domain.EduQuizAnswer;
import org.ruoyi.education.domain.EduQuizQuestion;
import org.ruoyi.education.domain.bo.EduQuizBo;
import org.ruoyi.education.domain.bo.EduQuizSubmitBo;
import org.ruoyi.education.domain.vo.EduQuizVo;
import org.ruoyi.education.mapper.EduQuestionMapper;
import org.ruoyi.education.mapper.EduQuizAnswerMapper;
import org.ruoyi.education.mapper.EduQuizMapper;
import org.ruoyi.education.mapper.EduQuizQuestionMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduQuizService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 随堂测验 Service 业务层处理
 */
@RequiredArgsConstructor
@Service
public class EduQuizServiceImpl implements IEduQuizService {

    private final EduQuizMapper quizMapper;
    private final EduQuizQuestionMapper quizQuestionMapper;
    private final EduQuizAnswerMapper answerMapper;
    private final EduQuestionMapper questionMapper;
    private final IEduEnrollmentService enrollmentService;

    @Override
    public TableDataInfo<EduQuizVo> queryPageList(EduQuizBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<EduQuiz> lqw = Wrappers.lambdaQuery(EduQuiz.class)
            .eq(bo.getCourseId() != null, EduQuiz::getCourseId, bo.getCourseId())
            .eq(bo.getStatus() != null, EduQuiz::getStatus, bo.getStatus())
            .orderByDesc(EduQuiz::getId);
        Page<EduQuizVo> page = quizMapper.selectVoPage(pageQuery.build(), lqw);
        page.getRecords().forEach(this::fillSummary);
        return TableDataInfo.build(page);
    }

    @Override
    public TableDataInfo<EduQuizVo> myPage(Long courseId, PageQuery pageQuery) {
        List<Long> courseIds = courseId != null ? List.of(courseId) : enrollmentService.myCourseIds();
        Page<EduQuizVo> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        if (courseIds.isEmpty()) {
            return TableDataInfo.build(page);
        }
        Page<EduQuizVo> result = quizMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduQuiz.class)
                .in(EduQuiz::getCourseId, courseIds)
                .in(EduQuiz::getStatus, 1, 2)
                .orderByDesc(EduQuiz::getId));
        result.getRecords().forEach(this::fillSummary);
        return TableDataInfo.build(result);
    }

    @Override
    public Map<String, Object> detail(Long quizId) {
        EduQuiz quiz = requireQuiz(quizId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", quiz.getId());
        data.put("courseId", quiz.getCourseId());
        data.put("title", quiz.getTitle());
        data.put("description", quiz.getDescription());
        data.put("status", quiz.getStatus());
        data.put("duration", quiz.getDuration());
        data.put("startTime", quiz.getStartTime());
        data.put("endTime", quiz.getEndTime());

        List<Long> questionIds = questionIdsOf(quizId);
        List<Map<String, Object>> questions = new ArrayList<>();
        for (Long questionId : questionIds) {
            EduQuestion question = questionMapper.selectById(questionId);
            if (question == null) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("questionId", question.getId());
            item.put("title", question.getTitle());
            item.put("type", question.getType());
            item.put("optionsJson", question.getOptionsJson());
            item.put("difficulty", question.getDifficulty());
            questions.add(item);
        }
        data.put("questions", questions);
        data.put("questionCount", questions.size());
        return data;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(EduQuizBo bo) {
        EduQuiz quiz = MapstructUtils.convert(bo, EduQuiz.class);
        if (quiz.getStatus() == null) {
            quiz.setStatus(0);
        }
        if (quiz.getDuration() == null) {
            quiz.setDuration(10);
        }
        boolean ok = quizMapper.insert(quiz) > 0;
        if (ok) {
            saveQuestions(quiz.getId(), bo.getQuestionIds());
        }
        return ok;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(EduQuizBo bo) {
        requireQuiz(bo.getId());
        boolean ok = quizMapper.updateById(MapstructUtils.convert(bo, EduQuiz.class)) > 0;
        if (ok && bo.getQuestionIds() != null && !bo.getQuestionIds().isEmpty()) {
            quizQuestionMapper.delete(
                Wrappers.lambdaQuery(EduQuizQuestion.class).eq(EduQuizQuestion::getQuizId, bo.getId()));
            saveQuestions(bo.getId(), bo.getQuestionIds());
        }
        return ok;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return false;
        }
        quizQuestionMapper.delete(
            Wrappers.lambdaQuery(EduQuizQuestion.class).in(EduQuizQuestion::getQuizId, ids));
        answerMapper.delete(
            Wrappers.lambdaQuery(EduQuizAnswer.class).in(EduQuizAnswer::getQuizId, ids));
        return quizMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean publish(Long quizId) {
        EduQuiz quiz = requireQuiz(quizId);
        if (questionIdsOf(quizId).isEmpty()) {
            throw new ServiceException("请先为测验添加题目");
        }
        quiz.setStatus(1);
        if (quiz.getStartTime() == null) {
            quiz.setStartTime(new Date());
        }
        return quizMapper.updateById(quiz) > 0;
    }

    @Override
    public Boolean finish(Long quizId) {
        EduQuiz quiz = requireQuiz(quizId);
        quiz.setStatus(2);
        quiz.setEndTime(new Date());
        return quizMapper.updateById(quiz) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submit(EduQuizSubmitBo bo) {
        EduQuiz quiz = requireQuiz(bo.getQuizId());
        if (!Objects.equals(quiz.getStatus(), 1)) {
            throw new ServiceException("该测验当前不可作答");
        }
        Long userId = LoginHelper.getUserId();
        Long answered = answerMapper.selectCount(
            Wrappers.lambdaQuery(EduQuizAnswer.class)
                .eq(EduQuizAnswer::getQuizId, quiz.getId())
                .eq(EduQuizAnswer::getUserId, userId));
        if (answered != null && answered > 0) {
            throw new ServiceException("你已提交过该测验，不能重复作答");
        }

        List<Long> quizQuestionIds = questionIdsOf(quiz.getId());
        int correct = 0;
        int total = quizQuestionIds.size();
        for (EduQuizSubmitBo.AnswerItem item : bo.getAnswers()) {
            if (!quizQuestionIds.contains(item.getQuestionId())) {
                continue;
            }
            EduQuestion question = questionMapper.selectById(item.getQuestionId());
            boolean isCorrect = question != null && question.getAnswer() != null
                && question.getAnswer().trim().equalsIgnoreCase(
                    item.getAnswer() == null ? "" : item.getAnswer().trim());
            if (isCorrect) {
                correct++;
            }
            EduQuizAnswer answer = new EduQuizAnswer();
            answer.setQuizId(quiz.getId());
            answer.setQuestionId(item.getQuestionId());
            answer.setUserId(userId);
            answer.setAnswer(item.getAnswer());
            answer.setIsCorrect(isCorrect ? 1 : 0);
            answer.setSubmitTime(new Date());
            answerMapper.insert(answer);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", total);
        result.put("correct", correct);
        result.put("score", total == 0 ? 0 : Math.round(correct * 100.0 / total));
        return result;
    }

    @Override
    public Map<String, Object> stats(Long quizId) {
        requireQuiz(quizId);
        List<Long> questionIds = questionIdsOf(quizId);
        List<EduQuizAnswer> answers = answerMapper.selectList(
            Wrappers.lambdaQuery(EduQuizAnswer.class).eq(EduQuizAnswer::getQuizId, quizId));
        Set<Long> students = answers.stream().map(EduQuizAnswer::getUserId).collect(Collectors.toSet());

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("questionCount", questionIds.size());
        stats.put("studentCount", students.size());
        long correctCount = answers.stream().filter(a -> Objects.equals(a.getIsCorrect(), 1)).count();
        stats.put("answerCount", answers.size());
        stats.put("correctRate", answers.isEmpty() ? null
            : Math.round(correctCount * 1000.0 / answers.size()) / 10.0);

        List<Map<String, Object>> perQuestion = new ArrayList<>();
        for (Long questionId : questionIds) {
            List<EduQuizAnswer> qa = answers.stream()
                .filter(a -> Objects.equals(a.getQuestionId(), questionId)).toList();
            long qc = qa.stream().filter(a -> Objects.equals(a.getIsCorrect(), 1)).count();
            EduQuestion question = questionMapper.selectById(questionId);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("questionId", questionId);
            row.put("title", question == null ? "题目#" + questionId : question.getTitle());
            row.put("answerCount", qa.size());
            row.put("correctCount", qc);
            row.put("correctRate", qa.isEmpty() ? null : Math.round(qc * 1000.0 / qa.size()) / 10.0);
            perQuestion.add(row);
        }
        stats.put("perQuestion", perQuestion);
        return stats;
    }

    // ================= 私有 =================

    private EduQuiz requireQuiz(Long quizId) {
        EduQuiz quiz = quizMapper.selectById(quizId);
        if (quiz == null) {
            throw new ServiceException("测验不存在");
        }
        return quiz;
    }

    private List<Long> questionIdsOf(Long quizId) {
        return quizQuestionMapper.selectList(
                Wrappers.lambdaQuery(EduQuizQuestion.class)
                    .eq(EduQuizQuestion::getQuizId, quizId)
                    .orderByAsc(EduQuizQuestion::getSort))
            .stream().map(EduQuizQuestion::getQuestionId).toList();
    }

    private void saveQuestions(Long quizId, List<Long> questionIds) {
        if (questionIds == null) {
            return;
        }
        int sort = 0;
        for (Long questionId : questionIds) {
            EduQuizQuestion relation = new EduQuizQuestion();
            relation.setQuizId(quizId);
            relation.setQuestionId(questionId);
            relation.setSort(sort++);
            quizQuestionMapper.insert(relation);
        }
    }

    private void fillSummary(EduQuizVo vo) {
        vo.setQuestionIds(questionIdsOf(vo.getId()));
        vo.setQuestionCount(vo.getQuestionIds().size());
        Long answered = answerMapper.selectCount(
            Wrappers.lambdaQuery(EduQuizAnswer.class).eq(EduQuizAnswer::getQuizId, vo.getId()));
        vo.setAnsweredCount(answered == null ? 0 : answered);
        Long mine = answerMapper.selectCount(
            Wrappers.lambdaQuery(EduQuizAnswer.class)
                .eq(EduQuizAnswer::getQuizId, vo.getId())
                .eq(EduQuizAnswer::getUserId, LoginHelper.getUserId()));
        vo.setSubmitted(mine != null && mine > 0);
        if (vo.getSubmitted()) {
            long correct = answerMapper.selectList(
                    Wrappers.lambdaQuery(EduQuizAnswer.class)
                        .eq(EduQuizAnswer::getQuizId, vo.getId())
                        .eq(EduQuizAnswer::getUserId, LoginHelper.getUserId()))
                .stream().filter(a -> Objects.equals(a.getIsCorrect(), 1)).count();
            int total = vo.getQuestionCount() == 0 ? 1 : vo.getQuestionCount();
            vo.setMyScore((int) Math.round(correct * 100.0 / total));
        }
    }
}
