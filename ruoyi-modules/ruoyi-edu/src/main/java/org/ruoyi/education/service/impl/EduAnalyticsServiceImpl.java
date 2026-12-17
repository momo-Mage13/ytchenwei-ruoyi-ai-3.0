package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.domain.EduAnswerRecord;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.EduHomework;
import org.ruoyi.education.domain.EduKnowledgePoint;
import org.ruoyi.education.domain.EduQuestion;
import org.ruoyi.education.domain.EduReviewItem;
import org.ruoyi.education.domain.EduTodo;
import org.ruoyi.education.domain.EduTraining;
import org.ruoyi.education.domain.EduTrainingStage;
import org.ruoyi.education.mapper.EduAnswerRecordMapper;
import org.ruoyi.education.mapper.EduCodeSubmissionMapper;
import org.ruoyi.education.mapper.EduHomeworkMapper;
import org.ruoyi.education.mapper.EduKnowledgePointMapper;
import org.ruoyi.education.mapper.EduQuestionMapper;
import org.ruoyi.education.mapper.EduReviewItemMapper;
import org.ruoyi.education.mapper.EduTodoMapper;
import org.ruoyi.education.mapper.EduTrainingMapper;
import org.ruoyi.education.mapper.EduTrainingStageMapper;
import org.ruoyi.education.service.IEduAnalyticsService;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.system.domain.EduCourse;
import org.ruoyi.system.domain.EduStudent;
import org.ruoyi.system.mapper.EduCourseMapper;
import org.ruoyi.system.mapper.EduStudentMapper;
import org.ruoyi.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 学情分析：全部指标从统一学习档案聚合，无二次录入
 */
@RequiredArgsConstructor
@Service
public class EduAnalyticsServiceImpl implements IEduAnalyticsService {

    private final EduCodeSubmissionMapper submissionMapper;
    private final EduAnswerRecordMapper answerRecordMapper;
    private final EduQuestionMapper questionMapper;
    private final EduKnowledgePointMapper knowledgePointMapper;
    private final EduHomeworkMapper homeworkMapper;
    private final EduTrainingMapper trainingMapper;
    private final EduTrainingStageMapper stageMapper;
    private final IEduEnrollmentService enrollmentService;
    private final SysUserMapper sysUserMapper;
    private final EduStudentMapper studentMapper;
    private final EduCourseMapper courseMapper;
    private final EduReviewItemMapper reviewItemMapper;
    private final EduTodoMapper todoMapper;

    @Override
    public Map<String, Object> classOverview(Long courseId) {
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        List<Long> userIds = userIdsOf(students);
        List<EduCodeSubmission> submissions = courseSubmissions(courseId);

        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("studentCount", students.size());
        overview.put("totalSubmissions", submissions.size());
        overview.put("avgScore", avg(effectiveScores(submissions)));

        long homeworkTotal = homeworkMapper.selectCount(Wrappers.lambdaQuery(EduHomework.class)
            .eq(EduHomework::getCourseId, courseId)
            .eq(EduHomework::getStatus, EduConstants.STATUS_PUBLISHED));
        long homeworkSubmitted = submissions.stream()
            .filter(s -> Integer.valueOf(EduConstants.SUBMIT_HOMEWORK).equals(s.getBizType()))
            .map(s -> s.getUserId() + ":" + s.getBizId())
            .collect(Collectors.toSet()).size();
        overview.put("homeworkPublishCount", homeworkTotal);
        overview.put("homeworkSubmitPairs", homeworkSubmitted);
        overview.put("homeworkSubmitRate", homeworkTotal == 0 || userIds.isEmpty() ? null
            : round(homeworkSubmitted * 100.0 / (homeworkTotal * userIds.size())));

        int stageTotal = 0;
        long stagePassed = 0;
        for (EduTraining training : publishedTrainings(courseId)) {
            List<EduTrainingStage> stages = stagesOf(training.getId());
            stageTotal += stages.size();
            for (EduTrainingStage stage : stages) {
                for (Long userId : userIds) {
                    if (bestEffective(userId, Integer.valueOf(EduConstants.SUBMIT_TRAINING),
                        stage.getId(), passLine(stage))) {
                        stagePassed++;
                    }
                }
            }
        }
        overview.put("trainingStageTotal", stageTotal);
        overview.put("trainingStagePassed", stagePassed);
        overview.put("trainingPassRate", stageTotal == 0 || userIds.isEmpty() ? null
            : round(stagePassed * 100.0 / ((long) stageTotal * userIds.size())));

        LocalDate since = LocalDate.now().minusDays(7);
        long activeStudents = submissions.stream()
            .filter(s -> toLocalDate(s.getSubmitTime()).isAfter(since))
            .map(EduCodeSubmission::getUserId).collect(Collectors.toSet()).size();
        overview.put("activeStudents7d", activeStudents);
        return overview;
    }

    @Override
    public List<Map<String, Object>> knowledgeMastery(Long courseId) {
        List<EduKnowledgePoint> kps = knowledgePointMapper.selectList(
            Wrappers.lambdaQuery(EduKnowledgePoint.class)
                .eq(EduKnowledgePoint::getCourseId, courseId)
                .orderByAsc(EduKnowledgePoint::getSortOrder));
        List<EduQuestion> questions = questionMapper.selectList(Wrappers.lambdaQuery(EduQuestion.class)
            .eq(EduQuestion::getCourseId, courseId));
        Map<Long, EduQuestion> questionMap = questions.stream()
            .collect(Collectors.toMap(EduQuestion::getId, q -> q, (a, b) -> a));
        List<EduAnswerRecord> answers = answerRecordMapper.selectList(Wrappers.lambdaQuery(EduAnswerRecord.class)
            .eq(EduAnswerRecord::getCourseId, courseId));
        List<EduCodeSubmission> submissions = courseSubmissions(courseId);
        // biz → 关联知识点串
        Map<Long, String> activityKps = new LinkedHashMap<>();
        for (EduQuestion q : questions) {
            activityKps.put(q.getId(), q.getKnowledgePoints());
        }
        for (EduTraining training : publishedTrainings(courseId)) {
            for (EduTrainingStage stage : stagesOf(training.getId())) {
                activityKps.put(stage.getId(), stage.getKnowledgePoints());
            }
        }
        for (EduHomework homework : homeworkMapper.selectList(Wrappers.lambdaQuery(EduHomework.class)
            .eq(EduHomework::getCourseId, courseId))) {
            activityKps.put(homework.getId(), homework.getKnowledgePoints());
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (EduKnowledgePoint kp : kps) {
            int attempts = 0;
            BigDecimal scoreSum = BigDecimal.ZERO;
            // 选择题正确率
            for (EduAnswerRecord record : answers) {
                EduQuestion q = questionMap.get(record.getQuestionId());
                if (q == null || !kpReferenced(q.getKnowledgePoints(), kp.getId())) {
                    continue;
                }
                attempts++;
                scoreSum = scoreSum.add(record.getIsCorrect() != null && record.getIsCorrect() == 1
                    ? BigDecimal.valueOf(100) : BigDecimal.ZERO);
            }
            // 代码提交（练习/作业/实训关卡）取每人每活动最好成绩
            Map<String, BigDecimal> best = new LinkedHashMap<>();
            for (EduCodeSubmission s : submissions) {
                String kpCsv = activityKps.get(s.getBizId());
                if (s.getBizType() == null || !kpReferenced(kpCsv, kp.getId())
                    || Integer.valueOf(EduConstants.SUBMIT_DIAGNOSIS).equals(s.getBizType())) {
                    continue;
                }
                String key = s.getUserId() + ":" + s.getBizType() + ":" + s.getBizId();
                BigDecimal score = effective(s);
                if (score != null) {
                    best.merge(key, score, BigDecimal::max);
                }
            }
            for (BigDecimal score : best.values()) {
                attempts++;
                scoreSum = scoreSum.add(score);
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("kpId", kp.getId());
            item.put("name", kp.getName());
            item.put("category", kp.getCategory());
            item.put("attempts", attempts);
            item.put("mastery", attempts == 0 ? null
                : round(scoreSum.doubleValue() / attempts));
            result.add(item);
        }
        result.sort(Comparator.comparing(m -> m.get("mastery") == null ? -1.0
            : ((BigDecimal) m.get("mastery")).doubleValue()));
        return result;
    }

    @Override
    public List<Map<String, Object>> myKnowledgeMastery(Long courseId) {
        return knowledgeMasteryPersonal(courseId, LoginHelper.getUserId());
    }

    @Override
    public Map<String, Object> activityProgress(Long courseId) {
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        List<Long> userIds = userIdsOf(students);
        Map<String, Object> progress = new LinkedHashMap<>();
        List<Map<String, Object>> trainings = new ArrayList<>();
        for (EduTraining training : publishedTrainings(courseId)) {
            List<Map<String, Object>> stageViews = new ArrayList<>();
            for (EduTrainingStage stage : stagesOf(training.getId())) {
                long passed = 0;
                long attempted = 0;
                BigDecimal scoreSum = BigDecimal.ZERO;
                int scoreCnt = 0;
                for (Long userId : userIds) {
                    List<EduCodeSubmission> subs = submissionsOf(userId,
                        Integer.valueOf(EduConstants.SUBMIT_TRAINING), stage.getId());
                    if (!subs.isEmpty()) {
                        attempted++;
                    }
                    BigDecimal best = subs.stream().map(this::effective)
                        .filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
                    if (best != null) {
                        scoreSum = scoreSum.add(best);
                        scoreCnt++;
                    }
                    if (best != null && best.compareTo(passLine(stage)) >= 0) {
                        passed++;
                    }
                }
                Map<String, Object> sv = new LinkedHashMap<>();
                sv.put("stageId", stage.getId());
                sv.put("name", stage.getName());
                sv.put("sortOrder", stage.getSortOrder());
                sv.put("passScore", stage.getPassScore());
                sv.put("passedCount", passed);
                sv.put("attemptedCount", attempted);
                sv.put("avgScore", scoreCnt == 0 ? null : round(scoreSum.doubleValue() / scoreCnt));
                sv.put("passRate", userIds.isEmpty() ? null : round(passed * 100.0 / userIds.size()));
                stageViews.add(sv);
            }
            Map<String, Object> tv = new LinkedHashMap<>();
            tv.put("trainingId", training.getId());
            tv.put("name", training.getName());
            tv.put("gateMode", training.getGateMode());
            tv.put("stages", stageViews);
            trainings.add(tv);
        }
        progress.put("trainings", trainings);

        List<Map<String, Object>> homeworks = new ArrayList<>();
        for (EduHomework homework : homeworkMapper.selectList(Wrappers.lambdaQuery(EduHomework.class)
            .eq(EduHomework::getCourseId, courseId)
            .eq(EduHomework::getStatus, EduConstants.STATUS_PUBLISHED))) {
            long submitted = 0;
            long reviewed = 0;
            BigDecimal scoreSum = BigDecimal.ZERO;
            int scoreCnt = 0;
            for (Long userId : userIds) {
                List<EduCodeSubmission> subs = submissionsOf(userId,
                    Integer.valueOf(EduConstants.SUBMIT_HOMEWORK), homework.getId());
                if (!subs.isEmpty()) {
                    submitted++;
                    if (subs.stream().anyMatch(s ->
                        EduConstants.SUBMIT_STATUS_REVIEWED.equals(s.getStatus()))) {
                        reviewed++;
                    }
                }
                BigDecimal best = subs.stream().map(this::effective)
                    .filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
                if (best != null) {
                    scoreSum = scoreSum.add(best);
                    scoreCnt++;
                }
            }
            Map<String, Object> hv = new LinkedHashMap<>();
            hv.put("homeworkId", homework.getId());
            hv.put("title", homework.getTitle());
            hv.put("deadline", homework.getDeadline());
            hv.put("submittedCount", submitted);
            hv.put("submitRate", userIds.isEmpty() ? null : round(submitted * 100.0 / userIds.size()));
            hv.put("reviewedCount", reviewed);
            hv.put("avgScore", scoreCnt == 0 ? null : round(scoreSum.doubleValue() / scoreCnt));
            homeworks.add(hv);
        }
        progress.put("homeworks", homeworks);

        List<EduAnswerRecord> answers = answerRecordMapper.selectList(Wrappers.lambdaQuery(EduAnswerRecord.class)
            .eq(EduAnswerRecord::getCourseId, courseId));
        progress.put("choiceTotal", answers.size());
        progress.put("choiceCorrect", answers.stream()
            .filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 1).count());
        return progress;
    }

    @Override
    public List<Map<String, Object>> trend(Long courseId, Integer days) {
        int span = days == null || days < 7 ? 14 : Math.min(days, 60);
        List<EduCodeSubmission> submissions = courseSubmissions(courseId);
        Map<LocalDate, Long> counts = submissions.stream()
            .collect(Collectors.groupingBy(s -> toLocalDate(s.getSubmitTime()), Collectors.counting()));
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = span - 1; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", day.toString());
            item.put("count", counts.getOrDefault(day, 0L));
            result.add(item);
        }
        return result;
    }

    @Override
    public Map<String, Object> studentDetail(Long courseId, Long userId) {
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        EduStudent student = students.stream()
            .filter(s -> userId.equals(s.getUserId())).findFirst()
            .orElseThrow(() -> new ServiceException("该学生不在此课程中"));

        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("userId", userId);
        detail.put("name", student.getName());
        detail.put("studentNo", student.getStudentNo());
        detail.put("clazz", student.getClazz());

        List<EduCodeSubmission> mine = submissionsOf(userId, null, null).stream()
            .filter(s -> courseId.equals(s.getCourseId())).toList();
        detail.put("totalSubmissions", mine.size());
        detail.put("avgScore", avg(effectiveScores(mine)));

        List<Map<String, Object>> stageStatus = new ArrayList<>();
        for (EduTraining training : publishedTrainings(courseId)) {
            for (EduTrainingStage stage : stagesOf(training.getId())) {
                List<EduCodeSubmission> subs = submissionsOf(userId,
                    Integer.valueOf(EduConstants.SUBMIT_TRAINING), stage.getId());
                BigDecimal best = subs.stream().map(this::effective)
                    .filter(Objects::nonNull).max(BigDecimal::compareTo).orElse(null);
                Map<String, Object> sv = new LinkedHashMap<>();
                sv.put("stageId", stage.getId());
                sv.put("name", training.getName() + " · " + stage.getName());
                sv.put("passed", best != null && best.compareTo(passLine(stage)) >= 0);
                sv.put("bestScore", best);
                sv.put("attempts", subs.size());
                stageStatus.add(sv);
            }
        }
        detail.put("stages", stageStatus);

        List<EduAnswerRecord> answers = answerRecordMapper.selectList(Wrappers.lambdaQuery(EduAnswerRecord.class)
            .eq(EduAnswerRecord::getUserId, userId)
            .eq(EduAnswerRecord::getCourseId, courseId));
        detail.put("choiceAnswers", answers.size());
        detail.put("choiceCorrect", answers.stream()
            .filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 1).count());

        detail.put("recentSubmissions", mine.stream()
            .sorted(Comparator.comparing(EduCodeSubmission::getSubmitTime,
                Comparator.nullsLast(Comparator.reverseOrder())))
            .limit(10)
            .map(s -> {
                Map<String, Object> sv = new LinkedHashMap<>();
                sv.put("id", s.getId());
                sv.put("bizType", s.getBizType());
                sv.put("bizId", s.getBizId());
                sv.put("objectiveScore", s.getObjectiveScore());
                sv.put("aiScore", s.getAiScore());
                sv.put("finalScore", s.getFinalScore());
                sv.put("teacherScore", s.getTeacherScore());
                sv.put("status", s.getStatus());
                sv.put("submitTime", s.getSubmitTime());
                return sv;
            }).toList());
        return detail;
    }

    @Override
    public Map<String, Object> myProfile() {
        Long userId = LoginHelper.getUserId();
        List<Long> courseIds = enrollmentService.myCourseIds();
        Map<String, Object> profile = new LinkedHashMap<>();
        if (courseIds.isEmpty()) {
            profile.put("courses", List.of());
            profile.put("totalSubmissions", 0);
            profile.put("knowledgeMastery", List.of());
            profile.put("recentSubmissions", List.of());
            return profile;
        }
        List<EduCodeSubmission> mine = submissionMapper.selectList(
            Wrappers.lambdaQuery(EduCodeSubmission.class)
                .eq(EduCodeSubmission::getUserId, userId)
                .in(EduCodeSubmission::getCourseId, courseIds)
                .orderByDesc(EduCodeSubmission::getSubmitTime));
        profile.put("totalSubmissions", mine.size());
        Map<Integer, Long> byType = mine.stream()
            .collect(Collectors.groupingBy(EduCodeSubmission::getBizType, Collectors.counting()));
        profile.put("diagnosisCount", byType.getOrDefault(1, 0L));
        profile.put("homeworkCount", byType.getOrDefault(2, 0L));
        profile.put("exerciseCount", byType.getOrDefault(3, 0L));
        profile.put("trainingCount", byType.getOrDefault(4, 0L));
        profile.put("avgScore", avg(effectiveScores(mine)));

        long studyDays = mine.stream().map(s -> toLocalDate(s.getSubmitTime()))
            .distinct().count();
        profile.put("studyDays", studyDays);

        List<Map<String, Object>> kps = new ArrayList<>();
        for (Long courseId : courseIds) {
            kps.addAll(knowledgeMasteryPersonal(courseId, userId));
        }
        profile.put("knowledgeMastery", kps);

        profile.put("recentSubmissions", mine.stream().limit(10).map(s -> {
            Map<String, Object> sv = new LinkedHashMap<>();
            sv.put("id", s.getId());
            sv.put("bizType", s.getBizType());
            sv.put("bizId", s.getBizId());
            sv.put("finalScore", s.getFinalScore());
            sv.put("objectiveScore", s.getObjectiveScore());
            sv.put("status", s.getStatus());
            sv.put("submitTime", s.getSubmitTime());
            return sv;
        }).toList());
        return profile;
    }

    @Override
    public Map<String, Object> courseQuality(Long courseId) {
        List<EduStudent> students = enrollmentService.courseStudents(courseId);
        List<Long> userIds = userIdsOf(students);
        List<EduCodeSubmission> submissions = courseSubmissions(courseId);

        // 每生有效成绩集合 → 生均分
        Map<Long, List<BigDecimal>> scoresByStudent = new LinkedHashMap<>();
        Map<Long, Long> submitCountByStudent = new LinkedHashMap<>();
        for (EduCodeSubmission s : submissions) {
            submitCountByStudent.merge(s.getUserId(), 1L, Long::sum);
            BigDecimal score = effective(s);
            if (score != null) {
                scoresByStudent.computeIfAbsent(s.getUserId(), k -> new ArrayList<>()).add(score);
            }
        }
        Map<Long, BigDecimal> avgByStudent = new LinkedHashMap<>();
        scoresByStudent.forEach((uid, list) ->
            avgByStudent.put(uid, round(list.stream().mapToDouble(BigDecimal::doubleValue).average().orElse(0))));

        // 成绩分布（按生均分分档）
        int excellent = 0;
        int good = 0;
        int medium = 0;
        int pass = 0;
        int fail = 0;
        for (BigDecimal avgScore : avgByStudent.values()) {
            double v = avgScore.doubleValue();
            if (v >= 90) {
                excellent++;
            } else if (v >= 80) {
                good++;
            } else if (v >= 70) {
                medium++;
            } else if (v >= 60) {
                pass++;
            } else {
                fail++;
            }
        }
        long graded = avgByStudent.size();
        long passedCount = excellent + good + medium + pass;

        Map<String, Object> quality = new LinkedHashMap<>();
        quality.put("studentCount", students.size());
        quality.put("gradedCount", graded);
        quality.put("noScoreCount", students.size() - graded);
        quality.put("avgScore", avg(new ArrayList<>(avgByStudent.values())));
        quality.put("passRate", graded == 0 ? null : round(passedCount * 100.0 / graded));

        Map<String, Object> distribution = new LinkedHashMap<>();
        distribution.put("excellent", excellent);
        distribution.put("good", good);
        distribution.put("medium", medium);
        distribution.put("pass", pass);
        distribution.put("fail", fail);
        quality.put("distribution", distribution);

        // 提交率（有提交的学生 / 选课学生）
        long submittedStudents = submitCountByStudent.keySet().stream().filter(userIds::contains).count();
        quality.put("submitRate", userIds.isEmpty() ? null : round(submittedStudents * 100.0 / userIds.size()));

        // 作业批阅率（已批阅提交 / 作业提交）
        List<EduCodeSubmission> homeworkSubs = submissions.stream()
            .filter(s -> Integer.valueOf(EduConstants.SUBMIT_HOMEWORK).equals(s.getBizType())).toList();
        long reviewedCount = homeworkSubs.stream()
            .filter(s -> EduConstants.SUBMIT_STATUS_REVIEWED.equals(s.getStatus())).count();
        quality.put("homeworkSubmitCount", homeworkSubs.size());
        quality.put("homeworkReviewedCount", reviewedCount);
        quality.put("reviewRate", homeworkSubs.isEmpty() ? null : round(reviewedCount * 100.0 / homeworkSubs.size()));

        // 近 7 天活跃
        LocalDate since = LocalDate.now().minusDays(7);
        quality.put("activeStudents7d", submissions.stream()
            .filter(s -> toLocalDate(s.getSubmitTime()).isAfter(since))
            .map(EduCodeSubmission::getUserId).collect(Collectors.toSet()).size());

        // 薄弱知识点 TOP5（复用掌握度口径，取掌握度最低且有作答记录的）
        List<Map<String, Object>> weak = new ArrayList<>();
        for (Map<String, Object> kp : knowledgeMastery(courseId)) {
            if (kp.get("mastery") == null) {
                continue;
            }
            weak.add(kp);
            if (weak.size() == 5) {
                break;
            }
        }
        quality.put("weakPoints", weak);

        // 需关注学生：零提交或生均分低于 60
        List<Map<String, Object>> attention = new ArrayList<>();
        for (EduStudent student : students) {
            if (student.getUserId() == null) {
                continue;
            }
            long count = submitCountByStudent.getOrDefault(student.getUserId(), 0L);
            BigDecimal avgScore = avgByStudent.get(student.getUserId());
            boolean noWork = count == 0;
            boolean lowScore = avgScore != null && avgScore.doubleValue() < 60;
            if (!noWork && !lowScore) {
                continue;
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("userId", student.getUserId());
            row.put("name", student.getName());
            row.put("studentNo", student.getStudentNo());
            row.put("clazz", student.getClazz());
            row.put("avgScore", avgScore);
            row.put("submissionCount", count);
            row.put("reason", noWork ? "零提交" : "生均分低于60");
            attention.add(row);
        }
        attention.sort(Comparator.comparing(m -> m.get("avgScore") == null
            ? -1.0 : ((BigDecimal) m.get("avgScore")).doubleValue()));
        quality.put("attentionStudents", attention);
        return quality;
    }

    @Override
    public Map<String, Object> studentArchive(Long userId) {
        EduStudent student = studentMapper.selectOne(
            Wrappers.lambdaQuery(EduStudent.class).eq(EduStudent::getUserId, userId));
        if (student == null) {
            throw new ServiceException("学生不存在或未绑定账号");
        }

        List<Long> courseIds = enrollmentService.courseIdsOfStudent(userId);
        Map<String, Object> archive = new LinkedHashMap<>();

        Map<String, Object> basic = new LinkedHashMap<>();
        basic.put("userId", userId);
        basic.put("name", student.getName());
        basic.put("studentNo", student.getStudentNo());
        basic.put("clazz", student.getClazz());
        basic.put("major", student.getMajor());
        archive.put("basic", basic);
        archive.put("courseCount", courseIds.size());

        // 跨课程提交聚合
        List<EduCodeSubmission> all = submissionsOf(userId, null, null);
        Map<Long, List<EduCodeSubmission>> byCourse = all.stream()
            .filter(s -> s.getCourseId() != null)
            .collect(Collectors.groupingBy(EduCodeSubmission::getCourseId));

        List<Map<String, Object>> courses = new ArrayList<>();
        for (Long courseId : courseIds) {
            EduCourse course = courseMapper.selectById(courseId);
            List<EduCodeSubmission> subs = byCourse.getOrDefault(courseId, List.of());
            BigDecimal avgScore = avg(effectiveScores(subs));
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("courseId", courseId);
            row.put("courseName", course == null ? "课程#" + courseId : course.getCourseName());
            row.put("submissionCount", subs.size());
            row.put("avgScore", avgScore);
            row.put("passed", avgScore != null && avgScore.doubleValue() >= 60);
            row.put("lastSubmitTime", subs.stream().map(EduCodeSubmission::getSubmitTime)
                .filter(Objects::nonNull).max(Comparator.naturalOrder()).orElse(null));
            courses.add(row);
        }
        archive.put("courses", courses);

        // 跨课程薄弱知识点（掌握度最低 5 个）
        List<Map<String, Object>> weak = new ArrayList<>();
        for (Long courseId : courseIds) {
            for (Map<String, Object> kp : knowledgeMasteryPersonal(courseId, userId)) {
                if (kp.get("mastery") == null) {
                    continue;
                }
                Map<String, Object> item = new LinkedHashMap<>(kp);
                item.put("courseId", courseId);
                weak.add(item);
            }
        }
        weak.sort(Comparator.comparing(m -> ((BigDecimal) m.get("mastery")).doubleValue()));
        archive.put("weakPoints", weak.stream().limit(5).toList());

        // 复盘记录与待办统计
        archive.put("reviewPending", countOrNull(reviewItemMapper.selectCount(
            Wrappers.lambdaQuery(EduReviewItem.class)
                .eq(EduReviewItem::getStudentId, userId)
                .eq(EduReviewItem::getStatus, 0))));
        archive.put("reviewMastered", countOrNull(reviewItemMapper.selectCount(
            Wrappers.lambdaQuery(EduReviewItem.class)
                .eq(EduReviewItem::getStudentId, userId)
                .eq(EduReviewItem::getStatus, 1))));
        archive.put("todoPending", countOrNull(todoMapper.selectCount(
            Wrappers.lambdaQuery(EduTodo.class)
                .eq(EduTodo::getUserId, userId)
                .eq(EduTodo::getStatus, 0))));
        archive.put("todoFinished", countOrNull(todoMapper.selectCount(
            Wrappers.lambdaQuery(EduTodo.class)
                .eq(EduTodo::getUserId, userId)
                .eq(EduTodo::getStatus, 1))));

        // 最近动态
        archive.put("recentSubmissions", all.stream()
            .sorted(Comparator.comparing(EduCodeSubmission::getSubmitTime,
                Comparator.nullsLast(Comparator.reverseOrder())))
            .limit(10)
            .map(s -> {
                Map<String, Object> sv = new LinkedHashMap<>();
                sv.put("courseId", s.getCourseId());
                sv.put("bizType", s.getBizType());
                sv.put("bizId", s.getBizId());
                sv.put("finalScore", s.getFinalScore());
                sv.put("objectiveScore", s.getObjectiveScore());
                sv.put("status", s.getStatus());
                sv.put("submitTime", s.getSubmitTime());
                return sv;
            }).toList());
        return archive;
    }

    private long countOrNull(Long value) {
        return value == null ? 0 : value;
    }

    @Override
    public Map<String, Object> masteryProfile() {
        Long userId = LoginHelper.getUserId();
        List<Long> courseIds = enrollmentService.myCourseIds();
        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("courseCount", courseIds.size());

        // 各课程知识点掌握度
        List<Map<String, Object>> courses = new ArrayList<>();
        List<BigDecimal> allMastery = new ArrayList<>();
        for (Long courseId : courseIds) {
            EduCourse course = courseMapper.selectById(courseId);
            List<Map<String, Object>> kps = knowledgeMasteryPersonal(courseId, userId);
            List<BigDecimal> values = kps.stream()
                .map(k -> (BigDecimal) k.get("mastery"))
                .filter(Objects::nonNull).toList();
            BigDecimal courseAvg = avg(values);
            allMastery.addAll(values);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("courseId", courseId);
            row.put("courseName", course == null ? "课程#" + courseId : course.getCourseName());
            row.put("avgMastery", courseAvg);
            row.put("knowledgePoints", kps);
            courses.add(row);
        }
        profile.put("courses", courses);
        profile.put("avgMastery", avg(allMastery));

        // 能力维度
        Map<String, Object> dims = new LinkedHashMap<>();
        List<EduAnswerRecord> answers = answerRecordMapper.selectList(
            Wrappers.lambdaQuery(EduAnswerRecord.class).eq(EduAnswerRecord::getUserId, userId));
        long correct = answers.stream().filter(a -> a.getIsCorrect() != null && a.getIsCorrect() == 1).count();
        dims.put("practiceTotal", answers.size());
        dims.put("practiceCorrect", correct);
        dims.put("practiceCorrectRate", answers.isEmpty() ? null
            : round(correct * 100.0 / answers.size()));

        List<EduCodeSubmission> homework = submissionMapper.selectList(
            Wrappers.lambdaQuery(EduCodeSubmission.class)
                .eq(EduCodeSubmission::getUserId, userId)
                .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_HOMEWORK)));
        dims.put("homeworkCount", homework.size());
        dims.put("homeworkAvgScore", avg(effectiveScores(homework)));

        int stageTotal = 0;
        int stagePassed = 0;
        for (Long courseId : courseIds) {
            for (EduTraining training : publishedTrainings(courseId)) {
                for (EduTrainingStage stage : stagesOf(training.getId())) {
                    stageTotal++;
                    if (bestEffective(userId, Integer.valueOf(EduConstants.SUBMIT_TRAINING),
                        stage.getId(), passLine(stage))) {
                        stagePassed++;
                    }
                }
            }
        }
        dims.put("trainingStageTotal", stageTotal);
        dims.put("trainingStagePassed", stagePassed);
        dims.put("trainingPassRate", stageTotal == 0 ? null : round(stagePassed * 100.0 / stageTotal));

        long reviewTotal = countOrNull(reviewItemMapper.selectCount(
            Wrappers.lambdaQuery(EduReviewItem.class).eq(EduReviewItem::getStudentId, userId)));
        long reviewMastered = countOrNull(reviewItemMapper.selectCount(
            Wrappers.lambdaQuery(EduReviewItem.class)
                .eq(EduReviewItem::getStudentId, userId)
                .eq(EduReviewItem::getStatus, 1)));
        dims.put("reviewTotal", reviewTotal);
        dims.put("reviewMastered", reviewMastered);
        dims.put("reviewMasteryRate", reviewTotal == 0 ? null
            : round(reviewMastered * 100.0 / reviewTotal));
        profile.put("dims", dims);
        return profile;
    }

    // ================= 私有 =================

    private List<Map<String, Object>> knowledgeMasteryPersonal(Long courseId, Long userId) {
        // 复用班级口径，仅过滤本人记录
        List<EduKnowledgePoint> kps = knowledgePointMapper.selectList(
            Wrappers.lambdaQuery(EduKnowledgePoint.class)
                .eq(EduKnowledgePoint::getCourseId, courseId));
        Map<Long, String> activityKps = new LinkedHashMap<>();
        for (EduQuestion q : questionMapper.selectList(Wrappers.lambdaQuery(EduQuestion.class)
            .eq(EduQuestion::getCourseId, courseId))) {
            activityKps.put(q.getId(), q.getKnowledgePoints());
        }
        for (EduTraining training : publishedTrainings(courseId)) {
            for (EduTrainingStage stage : stagesOf(training.getId())) {
                activityKps.put(stage.getId(), stage.getKnowledgePoints());
            }
        }
        for (EduHomework homework : homeworkMapper.selectList(Wrappers.lambdaQuery(EduHomework.class)
            .eq(EduHomework::getCourseId, courseId))) {
            activityKps.put(homework.getId(), homework.getKnowledgePoints());
        }
        List<EduAnswerRecord> answers = answerRecordMapper.selectList(
            Wrappers.lambdaQuery(EduAnswerRecord.class)
                .eq(EduAnswerRecord::getUserId, userId)
                .eq(EduAnswerRecord::getCourseId, courseId));
        List<EduCodeSubmission> submissions = submissionsOf(userId, null, null).stream()
            .filter(s -> courseId.equals(s.getCourseId())).toList();

        List<Map<String, Object>> result = new ArrayList<>();
        for (EduKnowledgePoint kp : kps) {
            int attempts = 0;
            BigDecimal scoreSum = BigDecimal.ZERO;
            for (EduAnswerRecord record : answers) {
                String kpCsv = activityKps.get(record.getQuestionId());
                if (!kpReferenced(kpCsv, kp.getId())) {
                    continue;
                }
                attempts++;
                scoreSum = scoreSum.add(record.getIsCorrect() != null && record.getIsCorrect() == 1
                    ? BigDecimal.valueOf(100) : BigDecimal.ZERO);
            }
            Map<String, BigDecimal> best = new LinkedHashMap<>();
            for (EduCodeSubmission s : submissions) {
                if (Integer.valueOf(EduConstants.SUBMIT_DIAGNOSIS).equals(s.getBizType())
                    || !kpReferenced(activityKps.get(s.getBizId()), kp.getId())) {
                    continue;
                }
                BigDecimal score = effective(s);
                if (score != null) {
                    best.merge(s.getBizType() + ":" + s.getBizId(), score, BigDecimal::max);
                }
            }
            for (BigDecimal score : best.values()) {
                attempts++;
                scoreSum = scoreSum.add(score);
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", kp.getName());
            item.put("category", kp.getCategory());
            item.put("attempts", attempts);
            item.put("mastery", attempts == 0 ? null : round(scoreSum.doubleValue() / attempts));
            result.add(item);
        }
        return result;
    }

    private List<EduCodeSubmission> courseSubmissions(Long courseId) {
        return submissionMapper.selectList(Wrappers.lambdaQuery(EduCodeSubmission.class)
            .eq(EduCodeSubmission::getCourseId, courseId));
    }

    private List<EduCodeSubmission> submissionsOf(Long userId, Integer bizType, Long bizId) {
        return submissionMapper.selectList(Wrappers.lambdaQuery(EduCodeSubmission.class)
            .eq(EduCodeSubmission::getUserId, userId)
            .eq(bizType != null, EduCodeSubmission::getBizType, bizType)
            .eq(bizId != null, EduCodeSubmission::getBizId, bizId));
    }

    private boolean bestEffective(Long userId, Integer bizType, Long bizId, BigDecimal passLine) {
        return submissionsOf(userId, bizType, bizId).stream().map(this::effective)
            .filter(Objects::nonNull).anyMatch(score -> score.compareTo(passLine) >= 0);
    }

    private List<EduTraining> publishedTrainings(Long courseId) {
        return trainingMapper.selectList(Wrappers.lambdaQuery(EduTraining.class)
            .eq(EduTraining::getCourseId, courseId)
            .eq(EduTraining::getStatus, EduConstants.STATUS_PUBLISHED));
    }

    private List<EduTrainingStage> stagesOf(Long trainingId) {
        return stageMapper.selectList(Wrappers.lambdaQuery(EduTrainingStage.class)
            .eq(EduTrainingStage::getTrainingId, trainingId)
            .orderByAsc(EduTrainingStage::getSortOrder));
    }

    private List<Long> userIdsOf(List<EduStudent> students) {
        return students.stream().map(EduStudent::getUserId)
            .filter(Objects::nonNull).collect(Collectors.toList());
    }

    private BigDecimal effective(EduCodeSubmission s) {
        return s.getTeacherScore() != null ? s.getTeacherScore() : s.getFinalScore();
    }

    private List<BigDecimal> effectiveScores(List<EduCodeSubmission> submissions) {
        return submissions.stream().map(this::effective).filter(Objects::nonNull).toList();
    }

    private BigDecimal passLine(EduTrainingStage stage) {
        return BigDecimal.valueOf(stage.getPassScore() == null ? 60 : stage.getPassScore());
    }

    private BigDecimal avg(List<BigDecimal> scores) {
        return scores.isEmpty() ? null
            : round(scores.stream().mapToDouble(BigDecimal::doubleValue).average().orElse(0));
    }

    private BigDecimal round(double value) {
        return BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
    }

    private boolean kpReferenced(String knowledgePointsCsv, Long kpId) {
        if (StringUtils.isBlank(knowledgePointsCsv)) {
            return false;
        }
        for (String part : knowledgePointsCsv.split(",")) {
            if (String.valueOf(kpId).equals(part.trim())) {
                return true;
            }
        }
        return false;
    }

    private LocalDate toLocalDate(Date date) {
        return date == null ? LocalDate.EPOCH
            : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
