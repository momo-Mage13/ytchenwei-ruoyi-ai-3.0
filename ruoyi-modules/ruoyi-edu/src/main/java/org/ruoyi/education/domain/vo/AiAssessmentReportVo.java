package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * AI评估报告视图对象
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Data
public class AiAssessmentReportVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 综合评分
     */
    private BigDecimal overallScore;

    /**
     * 学习进度
     */
    private BigDecimal progress;

    /**
     * 知识点掌握情况
     */
    private List<KnowledgePointMastery> knowledgePoints;

    /**
     * 学习行为分析
     */
    private LearningBehaviorAnalysis behaviorAnalysis;

    /**
     * 薄弱环节
     */
    private List<String> weakPoints;

    /**
     * 优势领域
     */
    private List<String> strengths;

    /**
     * 改进建议
     */
    private List<String> suggestions;

    /**
     * 推荐学习路径
     */
    private Map<String, Object> recommendedPath;

    /**
     * 报告生成时间
     */
    private String generatedTime;

    /**
     * 知识点掌握情况
     */
    @Data
    public static class KnowledgePointMastery {
        /**
         * 知识点名称
         */
        private String name;

        /**
         * 掌握程度(0-100)
         */
        private BigDecimal masteryLevel;

        /**
         * 练习次数
         */
        private Integer practiceCount;

        /**
         * 正确率
         */
        private BigDecimal accuracyRate;
    }

    /**
     * 学习行为分析
     */
    @Data
    public static class LearningBehaviorAnalysis {
        /**
         * 总学习时长(小时)
         */
        private BigDecimal totalStudyHours;

        /**
         * 平均每日学习时长(分钟)
         */
        private BigDecimal avgDailyStudyMinutes;

        /**
         * 登录次数
         */
        private Integer loginCount;

        /**
         * 作业提交率
         */
        private BigDecimal homeworkSubmissionRate;

        /**
         * 参与度评分
         */
        private BigDecimal participationScore;

        /**
         * 学习习惯评价
         */
        private String studyHabitComment;
    }
}
