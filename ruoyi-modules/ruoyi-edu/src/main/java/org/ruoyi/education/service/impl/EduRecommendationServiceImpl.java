package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.deepseek.DeepSeekClient;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.EduHomework;
import org.ruoyi.education.domain.EduQuestion;
import org.ruoyi.education.domain.EduTraining;
import org.ruoyi.education.domain.EduTrainingStage;
import org.ruoyi.education.mapper.EduCodeSubmissionMapper;
import org.ruoyi.education.mapper.EduHomeworkMapper;
import org.ruoyi.education.mapper.EduQuestionMapper;
import org.ruoyi.education.mapper.EduTrainingMapper;
import org.ruoyi.education.mapper.EduTrainingStageMapper;
import org.ruoyi.education.service.IEduAnalyticsService;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduRecommendationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 个性化推荐：薄弱知识点 → 匹配未做/未通过的练习题与实训关卡 + LLM学习建议
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class EduRecommendationServiceImpl implements IEduRecommendationService {

    private final EduQuestionMapper questionMapper;
    private final EduTrainingMapper trainingMapper;
    private final EduTrainingStageMapper stageMapper;
    private final EduHomeworkMapper homeworkMapper;
    private final EduCodeSubmissionMapper submissionMapper;
    private final IEduEnrollmentService enrollmentService;
    private final IEduAnalyticsService analyticsService;
    private final DeepSeekClient deepSeekClient;

    @Override
    public Map<String, Object> myRecommendations(Long courseId) {
        Long userId = LoginHelper.getUserId();
        List<Long> courseIds = courseId != null ? List.of(courseId) : enrollmentService.myCourseIds();
        Map<String, Object> result = new LinkedHashMap<>();
        if (courseIds.isEmpty()) {
            result.put("items", List.of());
            result.put("advice", "你尚未选修课程，请联系教师加入班级。");
            return result;
        }
        Long focusCourse = courseIds.get(0);

        // 1. 薄弱知识点（本人掌握度<60 或从未练习，最薄弱在前，最多8个）
        List<Map<String, Object>> mastery = analyticsService.myKnowledgeMastery(focusCourse);
        List<String> weakNames = new ArrayList<>();
        Map<String, String> weakKpNameToId = new LinkedHashMap<>();
        for (Map<String, Object> kp : mastery) {
            if (weakNames.size() >= 8) {
                break;
            }
            BigDecimal m = (BigDecimal) kp.get("mastery");
            if (m == null || m.compareTo(BigDecimal.valueOf(60)) < 0) {
                weakNames.add(String.valueOf(kp.get("name")));
                weakKpNameToId.put(String.valueOf(kp.get("name")), String.valueOf(kp.get("kpId")));
            }
        }
        result.put("weakPoints", weakNames);

        // 2. 匹配推荐项
        List<Map<String, Object>> items = new ArrayList<>();
        List<EduQuestion> questions = questionMapper.selectList(Wrappers.lambdaQuery(EduQuestion.class)
            .eq(EduQuestion::getCourseId, focusCourse)
            .eq(EduQuestion::getStatus, 1));
        for (EduQuestion question : questions) {
            if (items.size() >= 6 || !kpIntersects(question.getKnowledgePoints(), weakKpNameToId.values())) {
                continue;
            }
            boolean mastered;
            if (question.getType() == 1) {
                mastered = false;
            } else {
                BigDecimal best = submissionMapper.selectList(Wrappers.lambdaQuery(EduCodeSubmission.class)
                        .eq(EduCodeSubmission::getUserId, userId)
                        .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_EXERCISE))
                        .eq(EduCodeSubmission::getBizId, question.getId()))
                    .stream().map(EduCodeSubmission::getObjectiveScore)
                    .filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
                mastered = best != null && best.compareTo(BigDecimal.valueOf(100)) >= 0;
            }
            if (!mastered) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("type", 1);
                item.put("id", question.getId());
                item.put("title", StringUtils.substring(question.getTitle(), 0, 60));
                item.put("reason", "针对薄弱知识点的练习题");
                items.add(item);
            }
        }

        for (EduTraining training : trainingMapper.selectList(Wrappers.lambdaQuery(EduTraining.class)
            .eq(EduTraining::getCourseId, focusCourse)
            .eq(EduTraining::getStatus, EduConstants.STATUS_PUBLISHED))) {
            for (EduTrainingStage stage : stageMapper.selectList(Wrappers.lambdaQuery(EduTrainingStage.class)
                .eq(EduTrainingStage::getTrainingId, training.getId())
                .orderByAsc(EduTrainingStage::getSortOrder))) {
                if (items.size() >= 8) {
                    break;
                }
                BigDecimal passLine = BigDecimal.valueOf(
                    stage.getPassScore() == null ? 60 : stage.getPassScore());
                BigDecimal best = submissionMapper.selectList(
                        Wrappers.lambdaQuery(EduCodeSubmission.class)
                            .eq(EduCodeSubmission::getUserId, userId)
                            .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_TRAINING))
                            .eq(EduCodeSubmission::getBizId, stage.getId()))
                    .stream().map(s -> s.getTeacherScore() != null ? s.getTeacherScore() : s.getFinalScore())
                    .filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
                boolean passed = best != null && best.compareTo(passLine) >= 0;
                if (!passed) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("type", 2);
                    item.put("id", stage.getId());
                    item.put("trainingId", training.getId());
                    item.put("title", training.getName() + " · " + stage.getName());
                    item.put("reason", "未通过的实训关卡");
                    items.add(item);
                }
            }
        }

        for (EduHomework homework : homeworkMapper.selectList(Wrappers.lambdaQuery(EduHomework.class)
            .eq(EduHomework::getCourseId, focusCourse)
            .eq(EduHomework::getStatus, EduConstants.STATUS_PUBLISHED)
            .orderByAsc(EduHomework::getDeadline))) {
            boolean submitted = submissionMapper.selectCount(
                Wrappers.lambdaQuery(EduCodeSubmission.class)
                    .eq(EduCodeSubmission::getUserId, userId)
                    .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_HOMEWORK))
                    .eq(EduCodeSubmission::getBizId, homework.getId())) > 0;
            if (!submitted) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("type", 3);
                item.put("id", homework.getId());
                item.put("title", homework.getTitle());
                item.put("deadline", homework.getDeadline());
                item.put("reason", "尚未提交的作业");
                items.add(item);
            }
        }
        result.put("items", items);

        // 3. LLM学习建议（不可用时降级为模板话术）
        String advice;
        if (!items.isEmpty() && deepSeekClient.isConfigured()) {
            try {
                Map<String, Object> ai = deepSeekClient.chatJson(
                    "你是编程课程助教，只输出JSON。",
                    "我的薄弱知识点：" + weakNames + "；待完成学习任务："
                        + items.stream().map(i -> String.valueOf(i.get("title"))).toList()
                        + "。请给出一段80字以内的个性化学习建议。返回JSON：{\"advice\":\"建议内容\"}",
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
                advice = ai == null ? null : String.valueOf(ai.get("advice"));
            } catch (Exception e) {
                log.warn("推荐建议生成失败: {}", e.getMessage());
                advice = null;
            }
        } else {
            advice = null;
        }
        result.put("advice", advice != null ? advice
            : "建议优先完成薄弱知识点对应的练习题，再挑战未通过的实训关卡，最后完成待交作业。");
        return result;
    }

    private boolean kpIntersects(String knowledgePoints, java.util.Collection<String> kpIds) {
        if (StringUtils.isBlank(knowledgePoints)) {
            return false;
        }
        for (String part : knowledgePoints.split(",")) {
            if (kpIds.contains(part.trim())) {
                return true;
            }
        }
        return false;
    }
}
