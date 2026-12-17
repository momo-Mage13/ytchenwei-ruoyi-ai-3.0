package org.ruoyi.education.service;

import java.util.Map;

/**
 * 个性化推荐服务：基于学习档案的薄弱知识点匹配练习/实训关卡/作业 + LLM学习建议
 */
public interface IEduRecommendationService {

    /** 我的推荐（courseId 为空时取第一门选修课程） */
    Map<String, Object> myRecommendations(Long courseId);
}
