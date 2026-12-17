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
import org.ruoyi.education.domain.EduJudgeCase;
import org.ruoyi.education.domain.EduTraining;
import org.ruoyi.education.domain.EduTrainingStage;
import org.ruoyi.education.domain.bo.EduCodeSubmitBo;
import org.ruoyi.education.domain.bo.EduReviewBo;
import org.ruoyi.education.domain.bo.EduTrainingBo;
import org.ruoyi.education.domain.bo.EduTrainingStageBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.domain.vo.EduTrainingStageVo;
import org.ruoyi.education.domain.vo.EduTrainingVo;
import org.ruoyi.education.mapper.EduCodeSubmissionMapper;
import org.ruoyi.education.mapper.EduJudgeCaseMapper;
import org.ruoyi.education.mapper.EduTrainingMapper;
import org.ruoyi.education.mapper.EduTrainingStageMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduSubmissionService;
import org.ruoyi.education.service.IEduTrainingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class EduTrainingServiceImpl extends ServiceImpl<EduTrainingMapper, EduTraining>
    implements IEduTrainingService {

    private final EduTrainingStageMapper stageMapper;
    private final EduJudgeCaseMapper judgeCaseMapper;
    private final EduCodeSubmissionMapper submissionMapper;
    private final JudgeService judgeService;
    private final IEduEnrollmentService enrollmentService;
    private final IEduSubmissionService submissionService;

    // ================= 教师端 =================

    @Override
    public TableDataInfo<EduTrainingVo> queryPageList(EduTrainingBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<EduTraining> lqw = Wrappers.lambdaQuery(EduTraining.class);
        lqw.eq(bo.getCourseId() != null, EduTraining::getCourseId, bo.getCourseId());
        lqw.like(StringUtils.isNotBlank(bo.getKeyword()), EduTraining::getName, bo.getKeyword());
        lqw.eq(bo.getStatus() != null, EduTraining::getStatus, bo.getStatus());
        lqw.orderByAsc(EduTraining::getSortOrder).orderByDesc(EduTraining::getId);
        Page<EduTrainingVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public EduTrainingVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public Boolean insertByBo(EduTrainingBo bo) {
        EduTraining add = MapstructUtils.convert(bo, EduTraining.class);
        if (add.getStatus() == null) {
            add.setStatus(EduConstants.STATUS_DRAFT);
        }
        return baseMapper.insert(add) > 0;
    }

    @Override
    public Boolean updateByBo(EduTrainingBo bo) {
        EduTraining update = MapstructUtils.convert(bo, EduTraining.class);
        return baseMapper.updateById(update) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteWithValidByIds(List<Long> ids) {
        for (Long trainingId : ids) {
            List<Long> stageIds = stageMapper.selectList(Wrappers.lambdaQuery(EduTrainingStage.class)
                    .eq(EduTrainingStage::getTrainingId, trainingId))
                .stream().map(EduTrainingStage::getId).toList();
            if (!stageIds.isEmpty()) {
                judgeCaseMapper.delete(Wrappers.lambdaQuery(EduJudgeCase.class)
                    .eq(EduJudgeCase::getBizType, Integer.valueOf(EduConstants.CASE_TRAINING))
                    .in(EduJudgeCase::getBizId, stageIds));
                stageMapper.deleteByIds(stageIds);
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean publish(Long id) {
        EduTraining training = baseMapper.selectById(id);
        if (training == null) {
            throw new ServiceException("实训不存在");
        }
        training.setStatus(EduConstants.STATUS_PUBLISHED);
        return baseMapper.updateById(training) > 0;
    }

    @Override
    public List<EduTrainingStageVo> stageList(Long trainingId) {
        return stageMapper.selectVoList(Wrappers.lambdaQuery(EduTrainingStage.class)
            .eq(EduTrainingStage::getTrainingId, trainingId)
            .orderByAsc(EduTrainingStage::getSortOrder));
    }

    @Override
    public Boolean stageInsert(EduTrainingStageBo bo) {
        EduTrainingStage add = MapstructUtils.convert(bo, EduTrainingStage.class);
        if (add.getStatus() == null) {
            add.setStatus(1);
        }
        if (add.getPassScore() == null) {
            add.setPassScore(60);
        }
        return stageMapper.insert(add) > 0;
    }

    @Override
    public Boolean stageUpdate(EduTrainingStageBo bo) {
        EduTrainingStage update = MapstructUtils.convert(bo, EduTrainingStage.class);
        return stageMapper.updateById(update) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean stageDelete(List<Long> ids) {
        if (!ids.isEmpty()) {
            judgeCaseMapper.delete(Wrappers.lambdaQuery(EduJudgeCase.class)
                .eq(EduJudgeCase::getBizType, Integer.valueOf(EduConstants.CASE_TRAINING))
                .in(EduJudgeCase::getBizId, ids));
        }
        return stageMapper.deleteByIds(ids) > 0;
    }

    @Override
    public TableDataInfo<EduCodeSubmissionVo> submissions(Long trainingId, Long stageId, PageQuery pageQuery) {
        if (stageId == null) {
            List<Long> stageIds = stageMapper.selectList(Wrappers.lambdaQuery(EduTrainingStage.class)
                    .eq(EduTrainingStage::getTrainingId, trainingId))
                .stream().map(EduTrainingStage::getId).toList();
            if (stageIds.isEmpty()) {
                return TableDataInfo.build(new Page<>(pageQuery.getPageNum(), pageQuery.getPageSize()));
            }
            Page<EduCodeSubmissionVo> page = submissionMapper.selectVoPage(pageQuery.build(),
                Wrappers.lambdaQuery(EduCodeSubmission.class)
                    .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_TRAINING))
                    .in(EduCodeSubmission::getBizId, stageIds)
                    .orderByDesc(EduCodeSubmission::getSubmitTime));
            fillStageNames(page.getRecords());
            return TableDataInfo.build(page);
        }
        TableDataInfo<EduCodeSubmissionVo> result = submissionService.pageByBiz(
            Integer.valueOf(EduConstants.SUBMIT_TRAINING), stageId, null, pageQuery);
        fillStageNames(result.getRows());
        return result;
    }

    @Override
    public Boolean review(EduReviewBo bo) {
        return submissionService.review(bo);
    }

    // ================= 学生端 =================

    @Override
    public List<Map<String, Object>> myList(Long courseId) {
        Long userId = LoginHelper.getUserId();
        List<Long> courseIds = courseId != null ? List.of(courseId) : enrollmentService.myCourseIds();
        if (courseIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<EduTraining> trainings = baseMapper.selectList(Wrappers.lambdaQuery(EduTraining.class)
            .in(EduTraining::getCourseId, courseIds)
            .eq(EduTraining::getStatus, EduConstants.STATUS_PUBLISHED)
            .orderByAsc(EduTraining::getSortOrder));
        List<Map<String, Object>> result = new ArrayList<>();
        for (EduTraining training : trainings) {
            List<EduTrainingStage> stages = orderedStages(training.getId());
            long passed = 0;
            Long nextStageId = null;
            boolean prevPassed = true;
            for (EduTrainingStage stage : stages) {
                boolean stagePassed = isStagePassed(userId, stage);
                if (stagePassed) {
                    passed++;
                }
                if (nextStageId == null && !stagePassed && prevPassed) {
                    nextStageId = stage.getId();
                }
                if (!stagePassed) {
                    prevPassed = false;
                }
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", training.getId());
            item.put("courseId", training.getCourseId());
            item.put("name", training.getName());
            item.put("intro", training.getIntro());
            item.put("difficulty", training.getDifficulty());
            item.put("hours", training.getHours());
            item.put("gateMode", training.getGateMode());
            item.put("stageCount", stages.size());
            item.put("passedCount", passed);
            item.put("nextStageId", nextStageId);
            item.put("progress", stages.isEmpty() ? 0
                : Math.round(passed * 100.0 / stages.size()));
            result.add(item);
        }
        return result;
    }

    @Override
    public Map<String, Object> workbench(Long trainingId) {
        Long userId = LoginHelper.getUserId();
        EduTraining training = baseMapper.selectById(trainingId);
        if (training == null || !EduConstants.STATUS_PUBLISHED.equals(training.getStatus())) {
            throw new ServiceException("实训不存在或未发布");
        }
        enrollmentService.checkEnrolled(training.getCourseId());

        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> trainingInfo = new LinkedHashMap<>();
        trainingInfo.put("id", training.getId());
        trainingInfo.put("name", training.getName());
        trainingInfo.put("intro", training.getIntro());
        trainingInfo.put("taskBook", training.getTaskBook());
        trainingInfo.put("guideBook", training.getGuideBook());
        trainingInfo.put("gateMode", training.getGateMode());
        trainingInfo.put("hours", training.getHours());
        result.put("training", trainingInfo);

        List<EduTrainingStage> stages = orderedStages(trainingId);
        List<Map<String, Object>> stageItems = new ArrayList<>();
        boolean prevPassed = true;
        for (EduTrainingStage stage : stages) {
            List<EduCodeSubmission> mine = submissionService.listOfUserBiz(
                userId, Integer.valueOf(EduConstants.SUBMIT_TRAINING), stage.getId());
            BigDecimal bestScore = mine.stream()
                .map(this::effectiveScore)
                .filter(s -> s != null)
                .max(BigDecimal::compareTo).orElse(null);
            boolean passed = bestScore != null
                && bestScore.compareTo(BigDecimal.valueOf(stage.getPassScore())) >= 0;
            boolean locked = Integer.valueOf(1).equals(training.getGateMode()) && !prevPassed;
            if (!passed) {
                prevPassed = false;
            }

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", stage.getId());
            item.put("name", stage.getName());
            item.put("description", stage.getDescription());
            item.put("guidance", stage.getGuidance());
            item.put("starterCode", stage.getStarterCode());
            item.put("language", StringUtils.defaultIfBlank(stage.getLanguage(), "c"));
            item.put("knowledgePoints", stage.getKnowledgePoints());
            item.put("passScore", stage.getPassScore());
            item.put("sortOrder", stage.getSortOrder());
            // 学生端仅返回用例名称，严禁期望输出
            item.put("caseNames", judgeCaseMapper.selectList(
                    Wrappers.lambdaQuery(EduJudgeCase.class)
                        .eq(EduJudgeCase::getBizType, Integer.valueOf(EduConstants.CASE_TRAINING))
                        .eq(EduJudgeCase::getBizId, stage.getId())
                        .eq(EduJudgeCase::getStatus, 1)
                        .orderByAsc(EduJudgeCase::getSortOrder))
                .stream().map(EduJudgeCase::getName).toList());
            item.put("locked", locked);
            item.put("passed", passed);
            item.put("bestScore", bestScore);
            item.put("attemptCount", mine.size());
            stageItems.add(item);
        }
        result.put("stages", stageItems);
        return result;
    }

    @Override
    public Map<String, Object> run(Long stageId, String code, String stdin) {
        EduTrainingStage stage = requireUnlockedStage(stageId);
        return judgeService.runWithInput(stage.getLanguage(), code, stdin);
    }

    @Override
    public EduCodeSubmissionVo submit(EduCodeSubmitBo bo) {
        EduTrainingStage stage = requireUnlockedStage(bo.getBizId());
        EduTraining training = baseMapper.selectById(stage.getTrainingId());
        if (training == null || !EduConstants.STATUS_PUBLISHED.equals(training.getStatus())) {
            throw new ServiceException("实训不存在或未发布");
        }
        if (!training.getCourseId().equals(bo.getCourseId())) {
            throw new ServiceException("关卡与课程不匹配");
        }

        EduCodeSubmission submission = new EduCodeSubmission();
        submission.setUserId(LoginHelper.getUserId());
        submission.setCourseId(bo.getCourseId());
        submission.setBizType(Integer.valueOf(EduConstants.SUBMIT_TRAINING));
        submission.setBizId(stage.getId());
        submission.setCode(bo.getCode());
        submission.setLanguage(StringUtils.defaultIfBlank(stage.getLanguage(), "c"));
        submission.setStatus(EduConstants.SUBMIT_STATUS_PENDING);
        submission.setSubmitTime(new Date());

        List<EduJudgeCase> cases = judgeCaseMapper.selectList(Wrappers.lambdaQuery(EduJudgeCase.class)
            .eq(EduJudgeCase::getBizType, Integer.valueOf(EduConstants.CASE_TRAINING))
            .eq(EduJudgeCase::getBizId, stage.getId())
            .eq(EduJudgeCase::getStatus, 1)
            .orderByAsc(EduJudgeCase::getSortOrder));
        judgeService.judge(submission, cases, stage.getName(), stage.getDescription());
        submissionMapper.insert(submission);
        return MapstructUtils.convert(submission, EduCodeSubmissionVo.class);
    }

    @Override
    public List<EduCodeSubmissionVo> myStageSubmissions(Long stageId) {
        List<EduCodeSubmission> list = submissionService.listOfUserBiz(
            LoginHelper.getUserId(), Integer.valueOf(EduConstants.SUBMIT_TRAINING), stageId);
        return list.stream().map(s -> MapstructUtils.convert(s, EduCodeSubmissionVo.class)).toList();
    }

    // ================= 私有辅助 =================

    private List<EduTrainingStage> orderedStages(Long trainingId) {
        return stageMapper.selectList(Wrappers.lambdaQuery(EduTrainingStage.class)
            .eq(EduTrainingStage::getTrainingId, trainingId)
            .orderByAsc(EduTrainingStage::getSortOrder));
    }

    private boolean isStagePassed(Long userId, EduTrainingStage stage) {
        BigDecimal best = submissionService.listOfUserBiz(
                userId, Integer.valueOf(EduConstants.SUBMIT_TRAINING), stage.getId())
            .stream().map(this::effectiveScore).filter(s -> s != null)
            .max(BigDecimal::compareTo).orElse(null);
        return best != null && best.compareTo(BigDecimal.valueOf(stage.getPassScore())) >= 0;
    }

    private EduTrainingStage requireUnlockedStage(Long stageId) {
        EduTrainingStage stage = stageMapper.selectById(stageId);
        if (stage == null || stage.getStatus() == null || stage.getStatus() != 1) {
            throw new ServiceException("关卡不存在或已停用");
        }
        EduTraining training = baseMapper.selectById(stage.getTrainingId());
        if (training == null || !EduConstants.STATUS_PUBLISHED.equals(training.getStatus())) {
            throw new ServiceException("实训不存在或未发布");
        }
        enrollmentService.checkEnrolled(training.getCourseId());
        if (Integer.valueOf(1).equals(training.getGateMode()) && !isPrevStagesPassed(training.getId(), stage)) {
            throw new ServiceException("闯关模式：请先通过前面的关卡");
        }
        return stage;
    }

    private boolean isPrevStagesPassed(Long trainingId, EduTrainingStage target) {
        Long userId = LoginHelper.getUserId();
        List<EduTrainingStage> stages = orderedStages(trainingId);
        for (EduTrainingStage stage : stages) {
            if (stage.getId().equals(target.getId())) {
                break;
            }
            if (!isStagePassed(userId, stage)) {
                return false;
            }
        }
        return true;
    }

    private void fillStageNames(List<EduCodeSubmissionVo> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        Map<Long, String> names = stageMapper.selectByIds(
                rows.stream().map(EduCodeSubmissionVo::getBizId).collect(Collectors.toSet()))
            .stream().collect(Collectors.toMap(EduTrainingStage::getId, EduTrainingStage::getName, (a, b) -> a));
        rows.forEach(r -> r.setBizName(names.get(r.getBizId())));
    }

    private BigDecimal effectiveScore(EduCodeSubmission s) {
        return s.getTeacherScore() != null ? s.getTeacherScore() : s.getFinalScore();
    }
}
