package org.ruoyi.education.service;

import org.ruoyi.education.domain.EduLearningPath;

import java.util.List;
import java.util.Map;

/**
 * 学习计划服务：LLM从真实活动目录生成，步骤完成状态由学习档案自动同步
 */
public interface IEduLearningPathService {

    /** 我的计划列表（含步骤与同步状态） */
    List<Map<String, Object>> myPlans();

    /** 生成学习计划（基于薄弱知识点与未完成活动目录） */
    Map<String, Object> generate(Long courseId, Integer days);

    /** 手动打卡步骤（仅非自动同步步骤） */
    Boolean checkStep(Long stepId);

    /** 删除我的计划（连同步骤） */
    Boolean deleteMyPlan(Long pathId);

    /** 档案实体查询（其他服务复用） */
    EduLearningPath getById(Long pathId);
}
