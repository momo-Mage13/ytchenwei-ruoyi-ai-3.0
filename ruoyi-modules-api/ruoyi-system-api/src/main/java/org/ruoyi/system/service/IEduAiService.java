package org.ruoyi.system.service;

/**
 * 教育AI服务接口
 * 用于集成现有的chat模块AI服务
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
public interface IEduAiService {

    /**
     * 生成课程大纲
     *
     * @param courseName 课程名称
     * @param description 课程描述
     * @param target 课程目标
     * @return AI生成的课程大纲
     */
    String generateCourseOutline(String courseName, String description, String target);

    /**
     * 分析学生学习行为
     *
     * @param studentId 学生ID
     * @param learningData 学习数据（JSON格式）
     * @return AI生成的学习行为分析报告
     */
    String analyzeStudentBehavior(Long studentId, String learningData);

    /**
     * 生成学习路径建议
     *
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @return AI生成的学习路径建议
     */
    String generateLearningPath(Long studentId, Long courseId);

    /**
     * 智能问答
     *
     * @param question 问题内容
     * @param context 上下文信息
     * @return AI回答
     */
    String answerQuestion(String question, String context);
}