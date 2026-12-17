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
import org.ruoyi.education.domain.EduPaper;
import org.ruoyi.education.domain.EduPaperQuestion;
import org.ruoyi.education.domain.EduQuestion;
import org.ruoyi.education.domain.bo.EduPaperBo;
import org.ruoyi.education.domain.vo.EduPaperVo;
import org.ruoyi.education.mapper.EduPaperMapper;
import org.ruoyi.education.mapper.EduPaperQuestionMapper;
import org.ruoyi.education.mapper.EduQuestionMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduMessageService;
import org.ruoyi.education.service.IEduPaperService;
import org.ruoyi.system.domain.EduCourse;
import org.ruoyi.system.mapper.EduCourseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 组卷与任务编排 Service 业务层处理
 */
@RequiredArgsConstructor
@Service
public class EduPaperServiceImpl implements IEduPaperService {

    private final EduPaperMapper paperMapper;
    private final EduPaperQuestionMapper paperQuestionMapper;
    private final EduQuestionMapper questionMapper;
    private final EduCourseMapper courseMapper;
    private final IEduEnrollmentService enrollmentService;
    private final IEduMessageService messageService;

    @Override
    public TableDataInfo<EduPaperVo> queryPageList(EduPaperBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<EduPaper> lqw = Wrappers.lambdaQuery(EduPaper.class)
            .eq(bo.getCourseId() != null, EduPaper::getCourseId, bo.getCourseId())
            .eq(bo.getPaperType() != null, EduPaper::getPaperType, bo.getPaperType())
            .eq(bo.getStatus() != null, EduPaper::getStatus, bo.getStatus())
            .orderByDesc(EduPaper::getId);
        Page<EduPaperVo> page = paperMapper.selectVoPage(pageQuery.build(), lqw);
        page.getRecords().forEach(this::fillSummary);
        return TableDataInfo.build(page);
    }

    @Override
    public TableDataInfo<EduPaperVo> myPage(Long courseId, PageQuery pageQuery) {
        List<Long> courseIds = courseId != null ? List.of(courseId) : enrollmentService.myCourseIds();
        Page<EduPaperVo> page = new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize());
        if (courseIds.isEmpty()) {
            return TableDataInfo.build(page);
        }
        Page<EduPaperVo> result = paperMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduPaper.class)
                .in(EduPaper::getCourseId, courseIds)
                .eq(EduPaper::getStatus, 2)
                .orderByDesc(EduPaper::getId));
        result.getRecords().forEach(this::fillSummary);
        return TableDataInfo.build(result);
    }

    @Override
    public Map<String, Object> detail(Long paperId) {
        EduPaper paper = requirePaper(paperId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", paper.getId());
        data.put("courseId", paper.getCourseId());
        data.put("title", paper.getTitle());
        data.put("paperType", paper.getPaperType());
        data.put("knowledgeScope", paper.getKnowledgeScope());
        data.put("difficulty", paper.getDifficulty());
        data.put("status", paper.getStatus());
        data.put("deadline", paper.getDeadline());
        data.put("totalScore", paper.getTotalScore());

        List<Map<String, Object>> questions = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        List<EduPaperQuestion> links = paperQuestionMapper.selectList(
            Wrappers.lambdaQuery(EduPaperQuestion.class)
                .eq(EduPaperQuestion::getPaperId, paperId)
                .orderByAsc(EduPaperQuestion::getSortOrder));
        for (EduPaperQuestion link : links) {
            EduQuestion question = questionMapper.selectById(link.getQuestionId());
            if (question == null) {
                continue;
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("questionId", question.getId());
            item.put("title", question.getTitle());
            item.put("type", question.getType());
            item.put("optionsJson", question.getOptionsJson());
            item.put("difficulty", question.getDifficulty());
            item.put("score", link.getScore());
            questions.add(item);
            if (link.getScore() != null) {
                total = total.add(link.getScore());
            }
        }
        data.put("questions", questions);
        data.put("questionCount", questions.size());
        data.put("totalScore", total);
        return data;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(EduPaperBo bo) {
        EduPaper paper = MapstructUtils.convert(bo, EduPaper.class);
        if (paper.getPaperType() == null) {
            paper.setPaperType("task");
        }
        if (paper.getDifficulty() == null) {
            paper.setDifficulty(3);
        }
        paper.setTeacherId(LoginHelper.getUserId());
        paper.setStatus(1);
        boolean ok = paperMapper.insert(paper) > 0;
        if (ok) {
            saveQuestions(paper.getId(), bo);
        }
        return ok;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(EduPaperBo bo) {
        EduPaper paper = requirePaper(bo.getId());
        paper.setTitle(bo.getTitle());
        paper.setPaperType(bo.getPaperType());
        paper.setKnowledgeScope(bo.getKnowledgeScope());
        paper.setDifficulty(bo.getDifficulty());
        paper.setDeadline(bo.getDeadline());
        boolean ok = paperMapper.updateById(paper) > 0;
        if (ok) {
            saveQuestions(paper.getId(), bo);
        }
        return ok;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteByIds(List<Long> ids) {
        paperQuestionMapper.delete(
            Wrappers.lambdaQuery(EduPaperQuestion.class).in(EduPaperQuestion::getPaperId, ids));
        return paperMapper.deleteByIds(ids) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean publish(Long paperId) {
        EduPaper paper = requirePaper(paperId);
        paper.setStatus(2);
        boolean ok = paperMapper.updateById(paper) > 0;
        if (ok) {
            messageService.syncPaperPublished(paper.getId(), paper.getCourseId(),
                paper.getTitle(), paper.getDeadline());
        }
        return ok;
    }

    // ================= 私有 =================

    private EduPaper requirePaper(Long id) {
        EduPaper paper = paperMapper.selectById(id);
        if (paper == null) {
            throw new ServiceException("试卷/任务不存在");
        }
        return paper;
    }

    /**
     * 重建题目关联：先删后插；分值未传则按题量均分 100 分
     */
    private void saveQuestions(Long paperId, EduPaperBo bo) {
        paperQuestionMapper.delete(
            Wrappers.lambdaQuery(EduPaperQuestion.class).eq(EduPaperQuestion::getPaperId, paperId));
        List<Long> questionIds = bo.getQuestionIds();
        if (questionIds == null || questionIds.isEmpty()) {
            updateTotalScore(paperId, BigDecimal.ZERO);
            return;
        }
        List<BigDecimal> scores = bo.getScores();
        BigDecimal each = BigDecimal.valueOf(100).divide(
            BigDecimal.valueOf(questionIds.size()), 2, RoundingMode.HALF_UP);
        int sort = 1;
        BigDecimal total = BigDecimal.ZERO;
        for (Long questionId : questionIds) {
            EduPaperQuestion link = new EduPaperQuestion();
            link.setPaperId(paperId);
            link.setQuestionId(questionId);
            link.setSortOrder(sort++);
            int idx = sort - 2;
            BigDecimal score = (scores != null && idx < scores.size() && scores.get(idx) != null)
                ? scores.get(idx) : each;
            link.setScore(score);
            paperQuestionMapper.insert(link);
            total = total.add(score);
        }
        updateTotalScore(paperId, total);
    }

    private void updateTotalScore(Long paperId, BigDecimal total) {
        EduPaper update = new EduPaper();
        update.setId(paperId);
        update.setTotalScore(total);
        paperMapper.updateById(update);
    }

    private void fillSummary(EduPaperVo vo) {
        if (vo.getId() == null) {
            return;
        }
        Long count = paperQuestionMapper.selectCount(
            Wrappers.lambdaQuery(EduPaperQuestion.class).eq(EduPaperQuestion::getPaperId, vo.getId()));
        vo.setQuestionCount(count == null ? 0 : count.intValue());
        if (vo.getCourseId() != null) {
            EduCourse course = courseMapper.selectById(vo.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getCourseName());
            }
        }
    }
}
