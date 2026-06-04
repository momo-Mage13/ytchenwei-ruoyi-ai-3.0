package org.ruoyi.education.service;

import org.ruoyi.education.domain.vo.AiAssessmentReportVo;

/**
 * AI评估报告Service接口
 *
 * @author ruoyi
 * @date 2025-05-07
 */
public interface IAiAssessmentService {

    /**
     * 生成学生综合评估报告
     *
     * @param studentId 学生ID
     * @param courseId  课程ID(可选)
     * @return 评估报告
     */
    AiAssessmentReportVo generateAssessmentReport(Long studentId, Long courseId);

    /**
     * 生成学生学习能力分析
     *
     * @param studentId 学生ID
     * @return 学习能力分析JSON字符串
     */
    String analyzeLearningAbility(Long studentId);

    /**
     * 生成作业批改反馈
     *
     * @param homeworkId 作业ID
     * @param content    作业内容
     * @return 批改反馈
     */
    String gradeHomework(Long homeworkId, String content);

    /**
     * AI学习建议生成
     *
     * @param studentId 学生ID
     * @return 学习建议
     */
    String generateLearningSuggestions(Long studentId);
}
