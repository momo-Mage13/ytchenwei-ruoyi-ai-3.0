package org.ruoyi.education.service;

import jakarta.servlet.http.HttpServletResponse;
import org.ruoyi.education.domain.bo.EduCourseGradeConfigBo;

import java.util.Map;

/**
 * 期末成绩册服务：按学习档案加权总评 + 按实训视图汇总 + 导出
 */
public interface IEduGradebookService {

    /** 成绩册总览：每生作业/实训/练习分 + 加权总评 + 排名 + 分布 */
    Map<String, Object> view(Long courseId);

    /** 按实训视图：各实训关卡通过率/均分（期末实训汇总分析） */
    Map<String, Object> trainingView(Long courseId);

    /** 查询权重配置（无则返回默认 40/40/20） */
    Map<String, Object> getConfig(Long courseId);

    /** 保存权重配置（三项之和必须为100） */
    void saveConfig(EduCourseGradeConfigBo bo);

    /** 导出成绩册 Excel */
    void export(Long courseId, HttpServletResponse response);
}
