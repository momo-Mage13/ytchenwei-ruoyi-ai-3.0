package org.ruoyi.education.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.education.ai.ThirdPartyAiServiceAdapter;
import org.ruoyi.education.service.ILearningPathRecommendationService;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 学习路径推荐Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LearningPathRecommendationServiceImpl implements ILearningPathRecommendationService {

    private final ThirdPartyAiServiceAdapter aiAdapter;
    private final ObjectMapper objectMapper;

    @Override
    public String generatePersonalizedPath(Long studentId, Long courseId) {
        String prompt = String.format("为学生ID=%d、课程ID=%d生成个性化学习路径，返回JSON：{\"pathName\":\"路径名\",\"totalDuration\":\"8周\",\"phases\":[{\"phase\":1,\"name\":\"阶段名\",\"duration\":\"2周\",\"topics\":[\"主题1\"]}],\"milestones\":[{\"week\":2,\"goal\":\"目标\"}]}", studentId, courseId);
        try {
            return aiAdapter.chat("你是一个学习路径规划专家。", prompt);
        } catch (Exception e) {
            log.error("生成学习路径失败", e);
            throw new RuntimeException("生成失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> analyzeLearningPattern(Long studentId) {
        String prompt = String.format("分析学生ID=%d的学习模式，返回JSON：{\"learningStyle\":\"视觉型\",\"preferredTime\":\"晚上\",\"avgSessionDuration\":45,\"completionRate\":85,\"paceType\":\"稳定型\",\"trend\":\"上升\",\"improvementRate\":15.5}", studentId);
        try {
            String result = aiAdapter.chat("你是一个学习行为分析专家。", prompt);
            String json = extractJson(result);
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("分析学习模式失败", e);
            throw new RuntimeException("分析失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> recommendCoursesByCollaborativeFiltering(Long studentId) {
        String prompt = String.format("基于协同过滤为学生ID=%d推荐课程，返回JSON数组：[{\"courseId\":101,\"courseName\":\"课程名\",\"reason\":\"推荐理由\",\"similarityScore\":92}]", studentId);
        try {
            String result = aiAdapter.chat("你是一个课程推荐专家。", prompt);
            String json = extractJson(result);
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("课程推荐失败", e);
            throw new RuntimeException("推荐失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> analyzeKnowledgeMastery(Long studentId, Long courseId) {
        String prompt = String.format("分析学生ID=%d在课程ID=%d的知识点掌握情况，返回JSON：{\"knowledgePoints\":[{\"name\":\"知识点\",\"mastery\":80,\"level\":\"良好\"}],\"overallMastery\":75,\"strongPoints\":[\"优势\"],\"weakPoints\":[\"薄弱\"]}", studentId, courseId);
        try {
            String result = aiAdapter.chat("你是一个知识掌握度分析专家。", prompt);
            String json = extractJson(result);
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("知识点掌握度分析失败", e);
            throw new RuntimeException("分析失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> predictLearningOutcome(Long studentId, Long courseId) {
        String prompt = String.format("预测学生ID=%d在课程ID=%d的学习效果，返回JSON：{\"expectedScore\":85,\"completionProbability\":90,\"estimatedCompletionDays\":30,\"difficultyLevel\":\"中等\",\"successFactors\":[\"因素1\"],\"riskFactors\":[\"风险1\"]}", studentId, courseId);
        try {
            String result = aiAdapter.chat("你是一个学习效果预测专家。", prompt);
            String json = extractJson(result);
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.error("学习效果预测失败", e);
            throw new RuntimeException("预测失败: " + e.getMessage());
        }
    }

    private String extractJson(String text) {
        if (text == null) return "{}";
        // 尝试提取JSON数组
        int arrStart = text.indexOf('[');
        int arrEnd = text.lastIndexOf(']');
        if (arrStart >= 0 && arrEnd > arrStart) return text.substring(arrStart, arrEnd + 1);
        // 尝试提取JSON对象
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) return text.substring(start, end + 1);
        return text;
    }
}
