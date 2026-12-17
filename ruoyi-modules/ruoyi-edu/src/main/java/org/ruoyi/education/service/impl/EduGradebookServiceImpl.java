package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.excel.utils.ExcelUtil;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.domain.EduAnswerRecord;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.EduCourseGradeConfig;
import org.ruoyi.education.domain.EduHomework;
import org.ruoyi.education.domain.EduQuestion;
import org.ruoyi.education.domain.EduTraining;
import org.ruoyi.education.domain.EduTrainingStage;
import org.ruoyi.education.domain.bo.EduCourseGradeConfigBo;
import org.ruoyi.education.domain.vo.EduGradebookRowVo;
import org.ruoyi.education.mapper.EduAnswerRecordMapper;
import org.ruoyi.education.mapper.EduCodeSubmissionMapper;
import org.ruoyi.education.mapper.EduCourseGradeConfigMapper;
import org.ruoyi.education.mapper.EduHomeworkMapper;
import org.ruoyi.education.mapper.EduQuestionMapper;
import org.ruoyi.education.mapper.EduTrainingMapper;
import org.ruoyi.education.mapper.EduTrainingStageMapper;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduGradebookService;
import org.ruoyi.system.domain.EduStudent;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 期末成绩册：全部从统一学习档案加权计算，无二次录入
 */
@RequiredArgsConstructor
@Service
public class EduGradebookServiceImpl implements IEduGradebookService {

    private final EduCourseGradeConfigMapper configMapper;
    private final EduCodeSubmissionMapper submissionMapper;
    private final EduAnswerRecordMapper answerRecordMapper;
    private final EduHomeworkMapper homeworkMapper;
    private final EduQuestionMapper questionMapper;
    private final EduTrainingMapper trainingMapper;
    private final EduTrainingStageMapper stageMapper;
    private final IEduEnrollmentService enrollmentService;

    @Override
    public Map<String, Object> view(Long courseId) {
        EduCourseGradeConfig cfg = configOf(courseId);
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        List<Long> userIds = students.stream().map(EduStudent::getUserId)
            .filter(Objects::nonNull).toList();

        List<EduHomework> homeworks = homeworkMapper.selectList(Wrappers.lambdaQuery(EduHomework.class)
            .eq(EduHomework::getCourseId, courseId)
            .eq(EduHomework::getStatus, EduConstants.STATUS_PUBLISHED));
        List<EduTrainingStage> stages = new ArrayList<>();
        for (EduTraining training : trainingMapper.selectList(Wrappers.lambdaQuery(EduTraining.class)
            .eq(EduTraining::getCourseId, courseId)
            .eq(EduTraining::getStatus, EduConstants.STATUS_PUBLISHED))) {
            stages.addAll(stageMapper.selectList(Wrappers.lambdaQuery(EduTrainingStage.class)
                .eq(EduTrainingStage::getTrainingId, training.getId())
                .orderByAsc(EduTrainingStage::getSortOrder)));
        }
        List<EduQuestion> questions = questionMapper.selectList(Wrappers.lambdaQuery(EduQuestion.class)
            .eq(EduQuestion::getCourseId, courseId)
            .eq(EduQuestion::getStatus, 1));

        Map<Long, List<EduCodeSubmission>> byUser = submissionMapper.selectList(
                Wrappers.lambdaQuery(EduCodeSubmission.class).eq(EduCodeSubmission::getCourseId, courseId))
            .stream().collect(Collectors.groupingBy(EduCodeSubmission::getUserId));
        Map<Long, List<EduAnswerRecord>> answersByUser = answerRecordMapper.selectList(
                Wrappers.lambdaQuery(EduAnswerRecord.class).eq(EduAnswerRecord::getCourseId, courseId))
            .stream().collect(Collectors.groupingBy(EduAnswerRecord::getUserId));
        List<Long> choiceIds = questions.stream().filter(q -> q.getType() == 1)
            .map(EduQuestion::getId).toList();
        List<Long> progIds = questions.stream().filter(q -> q.getType() == 2)
            .map(EduQuestion::getId).toList();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (EduStudent student : students) {
            Long userId = student.getUserId();
            if (userId == null) {
                continue;
            }
            List<EduCodeSubmission> subs = byUser.getOrDefault(userId, List.of());
            BigDecimal homeworkScore = avgBest(subs,
                Integer.valueOf(EduConstants.SUBMIT_HOMEWORK),
                homeworks.stream().map(EduHomework::getId).toList());
            BigDecimal trainingScore = avgBest(subs,
                Integer.valueOf(EduConstants.SUBMIT_TRAINING),
                stages.stream().map(EduTrainingStage::getId).toList());
            BigDecimal practiceScore = practiceScore(
                answersByUser.getOrDefault(userId, List.of()), subs, choiceIds, progIds);
            BigDecimal total = homeworkScore.multiply(cfg.getHomeworkWeight())
                .add(trainingScore.multiply(cfg.getTrainingWeight()))
                .add(practiceScore.multiply(cfg.getPracticeWeight()))
                .divide(BigDecimal.valueOf(100), 1, RoundingMode.HALF_UP);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("userId", userId);
            row.put("name", student.getName());
            row.put("studentNo", student.getStudentNo());
            row.put("clazz", student.getClazz());
            row.put("homeworkScore", homeworkScore);
            row.put("trainingScore", trainingScore);
            row.put("practiceScore", practiceScore);
            row.put("totalScore", total);
            rows.add(row);
        }
        rows.sort(Comparator.comparing(
            (Map<String, Object> r) -> (BigDecimal) r.get("totalScore")).reversed());
        int[] buckets = new int[5];
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).put("rank", i + 1);
            BigDecimal total = (BigDecimal) rows.get(i).get("totalScore");
            if (total.compareTo(BigDecimal.valueOf(90)) >= 0) {
                buckets[0]++;
            } else if (total.compareTo(BigDecimal.valueOf(80)) >= 0) {
                buckets[1]++;
            } else if (total.compareTo(BigDecimal.valueOf(70)) >= 0) {
                buckets[2]++;
            } else if (total.compareTo(BigDecimal.valueOf(60)) >= 0) {
                buckets[3]++;
            } else {
                buckets[4]++;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentCount", rows.size());
        result.put("weights", weightsMap(cfg));
        result.put("rows", rows);
        result.put("distribution", List.of(
            Map.of("label", "90-100", "count", buckets[0]),
            Map.of("label", "80-89", "count", buckets[1]),
            Map.of("label", "70-79", "count", buckets[2]),
            Map.of("label", "60-69", "count", buckets[3]),
            Map.of("label", "<60", "count", buckets[4])));
        return result;
    }

    @Override
    public Map<String, Object> trainingView(Long courseId) {
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        int studentCount = (int) students.stream().map(EduStudent::getUserId)
            .filter(Objects::nonNull).count();
        Map<Long, List<EduCodeSubmission>> byUserStage = submissionMapper.selectList(
                Wrappers.lambdaQuery(EduCodeSubmission.class)
                    .eq(EduCodeSubmission::getCourseId, courseId)
                    .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_TRAINING)))
            .stream().collect(Collectors.groupingBy(EduCodeSubmission::getUserId));

        List<Map<String, Object>> trainings = new ArrayList<>();
        for (EduTraining training : trainingMapper.selectList(Wrappers.lambdaQuery(EduTraining.class)
            .eq(EduTraining::getCourseId, courseId)
            .eq(EduTraining::getStatus, EduConstants.STATUS_PUBLISHED))) {
            List<Map<String, Object>> stageViews = new ArrayList<>();
            long passedSum = 0;
            BigDecimal rateSum = BigDecimal.ZERO;
            for (EduTrainingStage stage : stageMapper.selectList(Wrappers.lambdaQuery(EduTrainingStage.class)
                .eq(EduTrainingStage::getTrainingId, training.getId())
                .orderByAsc(EduTrainingStage::getSortOrder))) {
                long passed = 0;
                BigDecimal scoreSum = BigDecimal.ZERO;
                int scoreCnt = 0;
                for (EduStudent student : students) {
                    Long userId = student.getUserId();
                    if (userId == null) {
                        continue;
                    }
                    BigDecimal best = byUserStage.getOrDefault(userId, List.of()).stream()
                        .filter(s -> stage.getId().equals(s.getBizId()))
                        .map(EduGradebookServiceImpl::effective)
                        .filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
                    if (best != null) {
                        scoreSum = scoreSum.add(best);
                        scoreCnt++;
                        if (best.compareTo(BigDecimal.valueOf(
                            stage.getPassScore() == null ? 60 : stage.getPassScore())) >= 0) {
                            passed++;
                        }
                    }
                }
                BigDecimal passRate = studentCount == 0 ? BigDecimal.ZERO
                    : BigDecimal.valueOf(passed * 100.0 / studentCount).setScale(1, RoundingMode.HALF_UP);
                passedSum += passed;
                rateSum = rateSum.add(passRate);
                Map<String, Object> sv = new LinkedHashMap<>();
                sv.put("stageId", stage.getId());
                sv.put("name", stage.getName());
                sv.put("passScore", stage.getPassScore());
                sv.put("studentCount", studentCount);
                sv.put("passedCount", passed);
                sv.put("passRate", passRate);
                sv.put("avgScore", scoreCnt == 0 ? null
                    : BigDecimal.valueOf(scoreSum.doubleValue() / scoreCnt).setScale(1, RoundingMode.HALF_UP));
                stageViews.add(sv);
            }
            Map<String, Object> tv = new LinkedHashMap<>();
            tv.put("trainingId", training.getId());
            tv.put("name", training.getName());
            tv.put("stageCount", stageViews.size());
            tv.put("avgPassRate", stageViews.isEmpty() ? null
                : rateSum.divide(BigDecimal.valueOf(stageViews.size()), 1, RoundingMode.HALF_UP));
            tv.put("totalPassedPairs", passedSum);
            tv.put("stages", stageViews);
            trainings.add(tv);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("studentCount", studentCount);
        result.put("trainings", trainings);
        return result;
    }

    @Override
    public Map<String, Object> getConfig(Long courseId) {
        return weightsMap(configOf(courseId));
    }

    @Override
    public void saveConfig(EduCourseGradeConfigBo bo) {
        BigDecimal sum = bo.getHomeworkWeight().add(bo.getTrainingWeight()).add(bo.getPracticeWeight());
        if (sum.compareTo(BigDecimal.valueOf(100)) != 0) {
            throw new ServiceException("作业/实训/练习权重之和必须为100");
        }
        EduCourseGradeConfig cfg = configMapper.selectOne(Wrappers.lambdaQuery(EduCourseGradeConfig.class)
            .eq(EduCourseGradeConfig::getCourseId, bo.getCourseId()));
        if (cfg == null) {
            cfg = new EduCourseGradeConfig();
            cfg.setCourseId(bo.getCourseId());
            cfg.setHomeworkWeight(bo.getHomeworkWeight());
            cfg.setTrainingWeight(bo.getTrainingWeight());
            cfg.setPracticeWeight(bo.getPracticeWeight());
            configMapper.insert(cfg);
        } else {
            cfg.setHomeworkWeight(bo.getHomeworkWeight());
            cfg.setTrainingWeight(bo.getTrainingWeight());
            cfg.setPracticeWeight(bo.getPracticeWeight());
            configMapper.updateById(cfg);
        }
    }

    @Override
    public void export(Long courseId, HttpServletResponse response) {
        Map<String, Object> view = view(courseId);
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = (List<Map<String, Object>>) view.get("rows");
        List<EduGradebookRowVo> exportRows = rows.stream().map(r -> {
            EduGradebookRowVo vo = new EduGradebookRowVo();
            vo.setRank((Integer) r.get("rank"));
            vo.setStudentNo((String) r.get("studentNo"));
            vo.setName((String) r.get("name"));
            vo.setClazz((String) r.get("clazz"));
            vo.setHomeworkScore((BigDecimal) r.get("homeworkScore"));
            vo.setTrainingScore((BigDecimal) r.get("trainingScore"));
            vo.setPracticeScore((BigDecimal) r.get("practiceScore"));
            vo.setTotalScore((BigDecimal) r.get("totalScore"));
            return vo;
        }).toList();
        ExcelUtil.exportExcel(exportRows, "课程成绩册", EduGradebookRowVo.class, response);
    }

    // ================= 私有 =================

    private EduCourseGradeConfig configOf(Long courseId) {
        EduCourseGradeConfig cfg = configMapper.selectOne(
            Wrappers.lambdaQuery(EduCourseGradeConfig.class)
                .eq(EduCourseGradeConfig::getCourseId, courseId));
        if (cfg != null) {
            return cfg;
        }
        cfg = new EduCourseGradeConfig();
        cfg.setHomeworkWeight(BigDecimal.valueOf(40));
        cfg.setTrainingWeight(BigDecimal.valueOf(40));
        cfg.setPracticeWeight(BigDecimal.valueOf(20));
        return cfg;
    }

    private Map<String, Object> weightsMap(EduCourseGradeConfig cfg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("homeworkWeight", cfg.getHomeworkWeight());
        m.put("trainingWeight", cfg.getTrainingWeight());
        m.put("practiceWeight", cfg.getPracticeWeight());
        return m;
    }

    /** 某类活动的均分：每个活动取最好成绩，未提交按0计 */
    private BigDecimal avgBest(List<EduCodeSubmission> subs, Integer bizType, List<Long> bizIds) {
        if (bizIds.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (Long bizId : bizIds) {
            BigDecimal best = subs.stream()
                .filter(s -> bizType.equals(s.getBizType()) && bizId.equals(s.getBizId()))
                .map(EduGradebookServiceImpl::effective)
                .filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
            if (best != null) {
                sum = sum.add(best);
            }
        }
        return sum.divide(BigDecimal.valueOf(bizIds.size()), 1, RoundingMode.HALF_UP);
    }

    /** 练习分：选择题正确率与编程题均分（未做按0）各占一半，仅一侧有记录时取该侧 */
    private BigDecimal practiceScore(List<EduAnswerRecord> answers, List<EduCodeSubmission> subs,
                                     List<Long> choiceIds, List<Long> progIds) {
        BigDecimal choice = null;
        if (!choiceIds.isEmpty()) {
            List<EduAnswerRecord> mine = answers.stream()
                .filter(a -> choiceIds.contains(a.getQuestionId())).toList();
            if (!mine.isEmpty()) {
                long correct = mine.stream()
                    .filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 1).count();
                choice = BigDecimal.valueOf(correct * 100.0 / mine.size());
            }
        }
        BigDecimal prog = null;
        if (!progIds.isEmpty()) {
            BigDecimal sum = BigDecimal.ZERO;
            for (Long qid : progIds) {
                BigDecimal best = subs.stream()
                    .filter(s -> Integer.valueOf(EduConstants.SUBMIT_EXERCISE).equals(s.getBizType())
                        && qid.equals(s.getBizId()))
                    .map(EduGradebookServiceImpl::effective)
                    .filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
                if (best != null) {
                    sum = sum.add(best);
                }
            }
            prog = sum.divide(BigDecimal.valueOf(progIds.size()), 1, RoundingMode.HALF_UP);
        }
        if (choice != null && prog != null) {
            return choice.add(prog).divide(BigDecimal.valueOf(2), 1, RoundingMode.HALF_UP);
        }
        return (choice != null ? choice : (prog != null ? prog : BigDecimal.ZERO))
            .setScale(1, RoundingMode.HALF_UP);
    }

    private static BigDecimal effective(EduCodeSubmission s) {
        return s.getTeacherScore() != null ? s.getTeacherScore() : s.getFinalScore();
    }
}
