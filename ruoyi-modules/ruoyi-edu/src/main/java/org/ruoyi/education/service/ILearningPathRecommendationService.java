package org.ruoyi.education.service;

import java.util.List;
import java.util.Map;

/**
 * 学习路径推荐Service接口
 * 基于数据分析的个性化学习路径推荐
 *
 * @author ruoyi
 * @date 2025-05-07
 */
public interface ILearningPathRecommendationService {

    /**
     * 生成个性化学习路径推荐
     *
     * @param studentId 学生ID
     * @param courseId  课程ID
     * @return 学习路径推荐数据(JSON格式)
     */
    String generatePersonalizedPath(Long studentId, Long courseId);

    /**
     * 分析学生学习模式
     *
     * @param studentId 学生ID
     * @return 学习模式分析结果
     */
    Map<String, Object> analyzeLearningPattern(Long studentId);

    /**
     * 基于协同过滤的课程推荐
     *
     * @param studentId 学生ID
     * @return 推荐课程列表
     */
    List<Map<String, Object>> recommendCoursesByCollaborativeFiltering(Long studentId);

    /**
     * 知识点掌握度分析
     *
     * @param studentId 学生ID
     * @param courseId  课程ID
     * @return 知识点掌握度数据
     */
    Map<String, Object> analyzeKnowledgeMastery(Long studentId, Long courseId);

    /**
     * 预测学习效果
     *
     * @param studentId 学生ID
     * @param courseId  课程ID
     * @return 预测结果
     */
    Map<String, Object> predictLearningOutcome(Long studentId, Long courseId);
}
