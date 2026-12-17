package org.ruoyi.education.service;

import java.util.List;
import java.util.Map;

/**
 * 学情分析服务：统一从学习档案（edu_code_submission + edu_answer_record）聚合；
 * 教师端为班级视图，学生端 myProfile 为成长档案
 */
public interface IEduAnalyticsService {

    /** 班级总览：学生数/提交量/平均分/作业提交率/实训通关率/活跃度 */
    Map<String, Object> classOverview(Long courseId);

    /** 知识点掌握度（薄弱在前） */
    List<Map<String, Object>> knowledgeMastery(Long courseId);

    /** 本人知识点掌握度（薄弱在前，个性化推荐/成长档案用） */
    List<Map<String, Object>> myKnowledgeMastery(Long courseId);

    /** 活动进度：实训各关完成率与卡点、作业提交率、练习正确率 */
    Map<String, Object> activityProgress(Long courseId);

    /** 提交趋势（近N天） */
    List<Map<String, Object>> trend(Long courseId, Integer days);

    /** 学生个体详情 */
    Map<String, Object> studentDetail(Long courseId, Long userId);

    /** 学生成长档案（本人） */
    Map<String, Object> myProfile();

    /**
     * 教学质量看板（单课程）：成绩分布、及格率、提交率、批阅率、活跃度、薄弱知识点、需关注学生
     */
    Map<String, Object> courseQuality(Long courseId);

    /**
     * 学生学业档案（教师端，跨课程聚合）
     */
    Map<String, Object> studentArchive(Long userId);

    /**
     * 我的课程掌握度与能力档案（学生端，跨课程聚合）
     */
    Map<String, Object> masteryProfile();
}
