package org.ruoyi.education.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.deepseek.DeepSeekClient;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.domain.EduAnswerRecord;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.EduHomework;
import org.ruoyi.education.domain.EduLearningPath;
import org.ruoyi.education.domain.EduLearningPathStep;
import org.ruoyi.education.domain.EduQuestion;
import org.ruoyi.education.domain.EduTraining;
import org.ruoyi.education.domain.EduTrainingStage;
import org.ruoyi.education.mapper.EduAnswerRecordMapper;
import org.ruoyi.education.mapper.EduCodeSubmissionMapper;
import org.ruoyi.education.mapper.EduHomeworkMapper;
import org.ruoyi.education.mapper.EduLearningPathMapper;
import org.ruoyi.education.mapper.EduLearningPathStepMapper;
import org.ruoyi.education.mapper.EduQuestionMapper;
import org.ruoyi.education.mapper.EduTrainingMapper;
import org.ruoyi.education.mapper.EduTrainingStageMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduLearningPathService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 学习计划：真实活动目录选材生成 + 提交/作答记录懒同步
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class EduLearningPathServiceImpl implements IEduLearningPathService {

    private final EduLearningPathMapper pathMapper;
    private final EduLearningPathStepMapper stepMapper;
    private final EduQuestionMapper questionMapper;
    private final EduTrainingMapper trainingMapper;
    private final EduTrainingStageMapper stageMapper;
    private final EduHomeworkMapper homeworkMapper;
    private final EduCodeSubmissionMapper submissionMapper;
    private final EduAnswerRecordMapper answerRecordMapper;
    private final IEduEnrollmentService enrollmentService;
    private final DeepSeekClient deepSeekClient;

    @Override
    public List<Map<String, Object>> myPlans() {
        Long studentId = requireMyStudentId();
        List<EduLearningPath> paths = pathMapper.selectList(Wrappers.lambdaQuery(EduLearningPath.class)
            .eq(EduLearningPath::getStudentId, studentId)
            .orderByDesc(EduLearningPath::getId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (EduLearningPath path : paths) {
            List<EduLearningPathStep> steps = orderedSteps(path.getId());
            syncAutoSteps(path, steps);
            result.add(planView(path, steps));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> generate(Long courseId, Integer days) {
        Long userId = LoginHelper.getUserId();
        Long studentId = requireMyStudentId();
        enrollmentService.checkEnrolled(courseId);
        int planDays = days == null || days < 3 ? 7 : Math.min(days, 30);

        Map<String, Object> catalog = buildCatalog(userId, courseId);
        if (!deepSeekClient.isConfigured()) {
            throw new ServiceException("未配置DeepSeek API Key，无法生成学习计划");
        }

        String prompt = "请为C语言程序设计课程学生制定一份 " + planDays + " 天的学习计划。\n"
            + "候选活动目录（只能从中选择，不得虚构）：\n" + JSONUtil.toJsonStr(catalog) + "\n"
            + "要求：\n"
            + "1. 步骤数5到10个，按学习顺序排列，优先攻克薄弱知识点对应的练习题与未通过的实训关卡；\n"
            + "2. 关联活动的步骤给出 activityType（1练习题 2实训关卡 3作业）与对应 activityId，此类步骤系统会自动同步完成状态；\n"
            + "3. 可穿插少量阅读或自定义步骤（activityType为0或5，activityId为null）；\n"
            + "返回JSON：{\"pathName\":\"计划名\",\"steps\":[{\"title\":\"步骤标题\",\"activityType\":1,\"activityId\":123}]}";
        Map<String, Object> ai = deepSeekClient.chatJson(
            "你是严谨的编程课程助教，只输出JSON。", prompt, new TypeReference<LinkedHashMap<String, Object>>() {
            });
        if (ai == null || !(ai.get("steps") instanceof List<?> rawSteps) || rawSteps.isEmpty()) {
            throw new ServiceException("AI未返回有效的学习计划，请重试");
        }

        Set<Long> questionIds = idsOf(catalog.get("questions"));
        Set<Long> stageIds = idsOf(catalog.get("stages"));
        Set<Long> homeworkIds = idsOf(catalog.get("homeworks"));
        List<EduLearningPathStep> steps = new ArrayList<>();
        int no = 1;
        for (Object raw : rawSteps) {
            if (!(raw instanceof Map<?, ?> stepRaw) || steps.size() >= 12) {
                continue;
            }
            String title = String.valueOf(stepRaw.get("title"));
            Integer activityType = toInt(stepRaw.get("activityType"));
            Long activityId = toLong(stepRaw.get("activityId"));
            boolean linked = false;
            if (activityType != null && activityId != null) {
                if (activityType == 1 && questionIds.contains(activityId)
                    || activityType == 2 && stageIds.contains(activityId)
                    || activityType == 3 && homeworkIds.contains(activityId)) {
                    linked = true;
                }
            }
            EduLearningPathStep step = new EduLearningPathStep();
            step.setStepNo(no++);
            step.setTitle(title == null || "null".equals(title) ? "学习步骤" + no : title);
            step.setActivityType(linked ? activityType : EduConstants.PATH_ACTIVITY_CUSTOM);
            step.setActivityId(linked ? activityId : null);
            step.setAutoSync(linked ? 1 : 0);
            step.setStatus(EduConstants.PATH_STEP_TODO);
            steps.add(step);
        }
        if (steps.isEmpty()) {
            throw new ServiceException("AI生成的计划没有有效步骤，请重试");
        }

        EduLearningPath path = new EduLearningPath();
        path.setStudentId(studentId);
        path.setCourseId(courseId);
        path.setPathName(String.valueOf(ai.getOrDefault("pathName", planDays + "天学习计划")));
        path.setCurrentStep(0);
        path.setTotalSteps(steps.size());
        path.setProgress(BigDecimal.ZERO);
        path.setAiGenerated(1);
        path.setStatus("0");
        path.setStartTime(LocalDateTime.now());
        pathMapper.insert(path);
        for (EduLearningPathStep step : steps) {
            step.setPathId(path.getId());
            stepMapper.insert(step);
        }
        return planView(path, steps);
    }

    @Override
    public Boolean checkStep(Long stepId) {
        EduLearningPathStep step = stepMapper.selectById(stepId);
        if (step == null) {
            throw new ServiceException("步骤不存在");
        }
        EduLearningPath path = pathMapper.selectById(step.getPathId());
        Long studentId = requireMyStudentId();
        if (path == null || !studentId.equals(path.getStudentId())) {
            throw new ServiceException("无权操作该计划");
        }
        if (Integer.valueOf(1).equals(step.getAutoSync())) {
            throw new ServiceException("该步骤与学习活动关联，系统会根据你的提交记录自动更新完成状态");
        }
        if (EduConstants.PATH_STEP_DONE.equals(step.getStatus())) {
            return true;
        }
        step.setStatus(EduConstants.PATH_STEP_DONE);
        step.setCompletedTime(new Date());
        stepMapper.updateById(step);
        refreshProgress(path);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteMyPlan(Long pathId) {
        EduLearningPath path = pathMapper.selectById(pathId);
        Long studentId = requireMyStudentId();
        if (path == null || !studentId.equals(path.getStudentId())) {
            throw new ServiceException("计划不存在或无权删除");
        }
        stepMapper.delete(Wrappers.lambdaQuery(EduLearningPathStep.class)
            .eq(EduLearningPathStep::getPathId, pathId));
        return pathMapper.deleteById(pathId) > 0;
    }

    @Override
    public EduLearningPath getById(Long pathId) {
        return pathMapper.selectById(pathId);
    }

    // ================= 私有方法 =================

    private Long requireMyStudentId() {
        Long studentId = enrollmentService.myStudentId();
        if (studentId == null) {
            throw new ServiceException("当前账号未绑定学生信息，无法使用学习计划");
        }
        return studentId;
    }

    /**
     * 组装活动目录：未通过实训关卡 / 未完成作业 / 推荐练习题（优先薄弱知识点）
     */
    private Map<String, Object> buildCatalog(Long userId, Long courseId) {
        Map<String, Object> catalog = new LinkedHashMap<>();
        Set<Long> weakKpIds = new HashSet<>();
        List<Map<String, Object>> questions = new ArrayList<>();
        List<Map<String, Object>> stages = new ArrayList<>();
        List<Map<String, Object>> homeworks = new ArrayList<>();

        List<EduTraining> trainings = trainingMapper.selectList(Wrappers.lambdaQuery(EduTraining.class)
            .eq(EduTraining::getCourseId, courseId)
            .eq(EduTraining::getStatus, EduConstants.STATUS_PUBLISHED));
        for (EduTraining training : trainings) {
            for (EduTrainingStage stage : stageMapper.selectList(
                Wrappers.lambdaQuery(EduTrainingStage.class)
                    .eq(EduTrainingStage::getTrainingId, training.getId())
                    .orderByAsc(EduTrainingStage::getSortOrder))) {
                if (!stagePassed(userId, stage)) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("stageId", stage.getId());
                    item.put("title", training.getName() + " · " + stage.getName());
                    item.put("knowledgePoints", stage.getKnowledgePoints());
                    stages.add(item);
                    collectKpIds(stage.getKnowledgePoints(), weakKpIds);
                }
            }
        }

        for (EduHomework homework : homeworkMapper.selectList(Wrappers.lambdaQuery(EduHomework.class)
            .eq(EduHomework::getCourseId, courseId)
            .eq(EduHomework::getStatus, EduConstants.STATUS_PUBLISHED))) {
            boolean submitted = !submissionMapper.selectList(Wrappers.lambdaQuery(EduCodeSubmission.class)
                .eq(EduCodeSubmission::getUserId, userId)
                .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_HOMEWORK))
                .eq(EduCodeSubmission::getBizId, homework.getId())).isEmpty();
            if (!submitted) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("homeworkId", homework.getId());
                item.put("title", homework.getTitle());
                item.put("deadline", homework.getDeadline());
                homeworks.add(item);
            }
        }

        List<EduQuestion> courseQuestions = questionMapper.selectList(Wrappers.lambdaQuery(EduQuestion.class)
            .eq(EduQuestion::getCourseId, courseId)
            .eq(EduQuestion::getStatus, 1));
        List<EduAnswerRecord> myAnswers = answerRecordMapper.selectList(Wrappers.lambdaQuery(EduAnswerRecord.class)
            .eq(EduAnswerRecord::getUserId, userId));
        Map<Long, Boolean> choiceCorrect = new LinkedHashMap<>();
        for (EduAnswerRecord record : myAnswers) {
            choiceCorrect.merge(record.getQuestionId(), record.getIsCorrect() != null && record.getIsCorrect() == 1,
                (a, b) -> a || b);
        }
        for (EduQuestion question : courseQuestions) {
            collectKpIds(question.getKnowledgePoints(), weakKpIds);
        }
        for (EduQuestion question : courseQuestions) {
            boolean need;
            if (question.getType() == 1) {
                need = !choiceCorrect.getOrDefault(question.getId(), false);
            } else {
                BigDecimal best = bestObjective(userId, question.getId());
                need = best == null || best.compareTo(BigDecimal.valueOf(100)) < 0;
            }
            if (need && questions.size() < 15) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("questionId", question.getId());
                item.put("title", StringUtils.substring(question.getTitle(), 0, 80));
                item.put("type", question.getType());
                item.put("knowledgePoints", question.getKnowledgePoints());
                questions.add(item);
            }
        }

        catalog.put("questions", questions);
        catalog.put("stages", stages);
        catalog.put("homeworks", homeworks);
        catalog.put("weakKnowledgePointIds", weakKpIds);
        return catalog;
    }

    private boolean stagePassed(Long userId, EduTrainingStage stage) {
        BigDecimal passLine = BigDecimal.valueOf(stage.getPassScore() == null ? 60 : stage.getPassScore());
        return submissionMapper.selectList(Wrappers.lambdaQuery(EduCodeSubmission.class)
                .eq(EduCodeSubmission::getUserId, userId)
                .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_TRAINING))
                .eq(EduCodeSubmission::getBizId, stage.getId()))
            .stream().map(s -> s.getTeacherScore() != null ? s.getTeacherScore() : s.getFinalScore())
            .filter(Objects::nonNull)
            .anyMatch(score -> score.compareTo(passLine) >= 0);
    }

    private BigDecimal bestObjective(Long userId, Long questionId) {
        return submissionMapper.selectList(Wrappers.lambdaQuery(EduCodeSubmission.class)
                .eq(EduCodeSubmission::getUserId, userId)
                .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_EXERCISE))
                .eq(EduCodeSubmission::getBizId, questionId))
            .stream().map(EduCodeSubmission::getObjectiveScore)
            .filter(Objects::nonNull)
            .max(BigDecimal::compareTo).orElse(null);
    }

    private void collectKpIds(String knowledgePoints, Set<Long> target) {
        if (knowledgePoints == null || knowledgePoints.isBlank()) {
            return;
        }
        for (String part : knowledgePoints.split(",")) {
            try {
                target.add(Long.parseLong(part.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    /**
     * 懒同步：读取计划时根据学习档案自动更新关联步骤完成状态
     */
    private void syncAutoSteps(EduLearningPath path, List<EduLearningPathStep> steps) {
        Long userId = LoginHelper.getUserId();
        boolean changed = false;
        for (EduLearningPathStep step : steps) {
            if (!Integer.valueOf(1).equals(step.getAutoSync())
                || EduConstants.PATH_STEP_DONE.equals(step.getStatus())
                || step.getActivityId() == null || step.getActivityType() == null) {
                continue;
            }
            boolean done;
            switch (step.getActivityType()) {
                case 1 -> done = questionMastered(userId, step.getActivityId());
                case 2 -> done = trainingStageDone(userId, step.getActivityId());
                case 3 -> done = homeworkSubmitted(userId, step.getActivityId());
                default -> done = false;
            }
            if (done) {
                step.setStatus(EduConstants.PATH_STEP_DONE);
                step.setCompletedTime(new Date());
                stepMapper.updateById(step);
                changed = true;
            }
        }
        if (changed) {
            refreshProgress(path);
        }
    }

    private boolean questionMastered(Long userId, Long questionId) {
        EduQuestion question = questionMapper.selectById(questionId);
        if (question == null) {
            return false;
        }
        if (question.getType() == 1) {
            return answerRecordMapper.selectCount(Wrappers.lambdaQuery(EduAnswerRecord.class)
                .eq(EduAnswerRecord::getUserId, userId)
                .eq(EduAnswerRecord::getQuestionId, questionId)
                .eq(EduAnswerRecord::getIsCorrect, 1)) > 0;
        }
        BigDecimal best = bestObjective(userId, questionId);
        return best != null && best.compareTo(BigDecimal.valueOf(100)) >= 0;
    }

    private boolean trainingStageDone(Long userId, Long stageId) {
        EduTrainingStage stage = stageMapper.selectById(stageId);
        return stage != null && stagePassed(userId, stage);
    }

    private boolean homeworkSubmitted(Long userId, Long homeworkId) {
        return submissionMapper.selectCount(Wrappers.lambdaQuery(EduCodeSubmission.class)
            .eq(EduCodeSubmission::getUserId, userId)
            .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_HOMEWORK))
            .eq(EduCodeSubmission::getBizId, homeworkId)) > 0;
    }

    private void refreshProgress(EduLearningPath path) {
        List<EduLearningPathStep> steps = orderedSteps(path.getId());
        long done = steps.stream().filter(s -> EduConstants.PATH_STEP_DONE.equals(s.getStatus())).count();
        path.setCurrentStep((int) done);
        path.setTotalSteps(steps.size());
        path.setProgress(steps.isEmpty() ? BigDecimal.ZERO
            : BigDecimal.valueOf(done * 100.0 / steps.size()).setScale(2, RoundingMode.HALF_UP));
        if (!steps.isEmpty() && done >= steps.size()) {
            path.setStatus("1");
            path.setCompleteTime(LocalDateTime.now());
        }
        pathMapper.updateById(path);
    }

    private List<EduLearningPathStep> orderedSteps(Long pathId) {
        return stepMapper.selectList(Wrappers.lambdaQuery(EduLearningPathStep.class)
            .eq(EduLearningPathStep::getPathId, pathId)
            .orderByAsc(EduLearningPathStep::getStepNo));
    }

    private Map<String, Object> planView(EduLearningPath path, List<EduLearningPathStep> steps) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", path.getId());
        view.put("courseId", path.getCourseId());
        view.put("pathName", path.getPathName());
        view.put("totalSteps", path.getTotalSteps());
        view.put("currentStep", path.getCurrentStep());
        view.put("progress", path.getProgress());
        view.put("status", path.getStatus());
        view.put("startTime", path.getStartTime());
        view.put("completeTime", path.getCompleteTime());
        List<Map<String, Object>> stepViews = new ArrayList<>();
        for (EduLearningPathStep step : steps) {
            Map<String, Object> sv = new LinkedHashMap<>();
            sv.put("id", step.getId());
            sv.put("stepNo", step.getStepNo());
            sv.put("title", step.getTitle());
            sv.put("activityType", step.getActivityType());
            sv.put("activityId", step.getActivityId());
            sv.put("activityName", activityName(step));
            sv.put("autoSync", step.getAutoSync());
            sv.put("status", step.getStatus());
            sv.put("completedTime", step.getCompletedTime());
            stepViews.add(sv);
        }
        view.put("steps", stepViews);
        return view;
    }

    private String activityName(EduLearningPathStep step) {
        if (step.getActivityId() == null || step.getActivityType() == null) {
            return null;
        }
        return switch (step.getActivityType()) {
            case 1 -> {
                EduQuestion q = questionMapper.selectById(step.getActivityId());
                yield q == null ? null : StringUtils.substring(q.getTitle(), 0, 50);
            }
            case 2 -> {
                EduTrainingStage s = stageMapper.selectById(step.getActivityId());
                yield s == null ? null : s.getName();
            }
            case 3 -> {
                EduHomework h = homeworkMapper.selectById(step.getActivityId());
                yield h == null ? null : h.getTitle();
            }
            default -> null;
        };
    }

    private Set<Long> idsOf(Object catalogList) {
        Set<Long> ids = new HashSet<>();
        if (catalogList instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    for (Object key : map.keySet()) {
                        String name = String.valueOf(key);
                        if (name.endsWith("Id")) {
                            Long id = toLong(map.get(key));
                            if (id != null) {
                                ids.add(id);
                            }
                        }
                    }
                }
            }
        }
        return ids;
    }

    private Integer toInt(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
