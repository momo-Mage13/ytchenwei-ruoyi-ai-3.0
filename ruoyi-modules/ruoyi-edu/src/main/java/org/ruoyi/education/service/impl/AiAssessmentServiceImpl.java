package org.ruoyi.education.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.education.ai.ThirdPartyAiServiceAdapter;
import org.ruoyi.education.domain.vo.AiAssessmentReportVo;
import org.ruoyi.education.service.IAiAssessmentService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * AI评估报告Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiAssessmentServiceImpl implements IAiAssessmentService {

    private final ThirdPartyAiServiceAdapter aiAdapter;
    private final ObjectMapper objectMapper;

    @Override
    public AiAssessmentReportVo generateAssessmentReport(Long studentId, Long courseId) {
        String prompt = String.format("""
                请为学生ID=%d生成一份综合评估报告%s。
                返回严格的JSON格式（不要markdown），包含以下字段：
                {
                  "overallScore": 85,
                  "progress": 70,
                  "knowledgePoints": [{"name":"知识点名","masteryLevel":80,"practiceCount":10,"accuracyRate":85}],
                  "behaviorAnalysis": {"totalStudyHours":45,"avgDailyStudyMinutes":90,"loginCount":30,"homeworkSubmissionRate":95,"participationScore":88,"studyHabitComment":"评价"},
                  "weakPoints": ["薄弱点1","薄弱点2"],
                  "strengths": ["优势1","优势2"],
                  "suggestions": ["建议1","建议2","建议3"],
                  "recommendedPath": {"nextStep":"下一步","estimatedTime":"2周","difficulty":"中等","resources":["资源1","资源2"]}
                }
                """, studentId, courseId != null ? "，课程ID=" + courseId : "");

        try {
            String result = aiAdapter.chat("你是一个教育评估专家，请基于学生数据生成评估报告。", prompt);
            String json = extractJson(result);
            Map<String, Object> data = objectMapper.readValue(json, new TypeReference<>() {});

            AiAssessmentReportVo report = new AiAssessmentReportVo();
            report.setStudentId(studentId);
            report.setCourseId(courseId);
            report.setOverallScore(toBigDecimal(data.get("overallScore")));
            report.setProgress(toBigDecimal(data.get("progress")));
            report.setWeakPoints(toStringList(data.get("weakPoints")));
            report.setStrengths(toStringList(data.get("strengths")));
            report.setSuggestions(toStringList(data.get("suggestions")));
            report.setRecommendedPath(toMap(data.get("recommendedPath")));
            report.setGeneratedTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            if (data.get("knowledgePoints") instanceof List<?> list) {
                report.setKnowledgePoints(list.stream().map(item -> {
                    Map<String, Object> m = (Map<String, Object>) item;
                    AiAssessmentReportVo.KnowledgePointMastery kp = new AiAssessmentReportVo.KnowledgePointMastery();
                    kp.setName((String) m.get("name"));
                    kp.setMasteryLevel(toBigDecimal(m.get("masteryLevel")));
                    kp.setPracticeCount(m.get("practiceCount") instanceof Number n ? n.intValue() : 0);
                    kp.setAccuracyRate(toBigDecimal(m.get("accuracyRate")));
                    return kp;
                }).toList());
            }

            if (data.get("behaviorAnalysis") instanceof Map<?, ?> m) {
                AiAssessmentReportVo.LearningBehaviorAnalysis ba = new AiAssessmentReportVo.LearningBehaviorAnalysis();
                ba.setTotalStudyHours(toBigDecimal(m.get("totalStudyHours")));
                ba.setAvgDailyStudyMinutes(toBigDecimal(m.get("avgDailyStudyMinutes")));
                ba.setLoginCount(m.get("loginCount") instanceof Number n ? n.intValue() : 0);
                ba.setHomeworkSubmissionRate(toBigDecimal(m.get("homeworkSubmissionRate")));
                ba.setParticipationScore(toBigDecimal(m.get("participationScore")));
                ba.setStudyHabitComment((String) m.get("studyHabitComment"));
                report.setBehaviorAnalysis(ba);
            }

            return report;
        } catch (Exception e) {
            log.error("生成评估报告失败", e);
            throw new RuntimeException("生成评估报告失败: " + e.getMessage());
        }
    }

    @Override
    public String analyzeLearningAbility(Long studentId) {
        String prompt = String.format("分析学生ID=%d的学习能力，返回JSON：{\"learningSpeed\":\"快\",\"comprehension\":\"好\",\"retention\":\"优\",\"application\":\"中\",\"creativity\":\"好\",\"strength\":\"优势\",\"weakness\":\"不足\",\"recommendation\":\"建议\"}", studentId);
        try {
            return aiAdapter.chat("你是一个学习能力分析专家。", prompt);
        } catch (Exception e) {
            log.error("学习能力分析失败", e);
            throw new RuntimeException("分析失败: " + e.getMessage());
        }
    }

    @Override
    public String gradeHomework(Long homeworkId, String content) {
        String prompt = String.format("批改作业（ID=%d），学生提交内容：\n%s\n\n返回JSON：{\"score\":85,\"grade\":\"良好\",\"comments\":[\"评语\"],\"improvements\":[\"改进\"]}", homeworkId, content);
        try {
            return aiAdapter.chat("你是一个专业的作业批改老师。", prompt);
        } catch (Exception e) {
            log.error("作业批改失败", e);
            throw new RuntimeException("批改失败: " + e.getMessage());
        }
    }

    @Override
    public String generateLearningSuggestions(Long studentId) {
        String prompt = String.format("为学生ID=%d生成学习建议，返回JSON数组：[{\"category\":\"类别\",\"title\":\"标题\",\"content\":\"内容\",\"priority\":\"高/中/低\"}]", studentId);
        try {
            return aiAdapter.chat("你是一个学习规划专家。", prompt);
        } catch (Exception e) {
            log.error("生成学习建议失败", e);
            throw new RuntimeException("生成建议失败: " + e.getMessage());
        }
    }

    private String extractJson(String text) {
        if (text == null) return "{}";
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) return text.substring(start, end + 1);
        return text;
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        return BigDecimal.ZERO;
    }

    private List<String> toStringList(Object val) {
        if (val instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        return List.of();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> toMap(Object val) {
        if (val instanceof Map<?, ?> m) return (Map<String, Object>) m;
        return Map.of();
    }
}
