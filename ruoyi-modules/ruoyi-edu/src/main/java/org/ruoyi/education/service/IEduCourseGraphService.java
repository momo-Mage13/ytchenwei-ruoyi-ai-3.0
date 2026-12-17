package org.ruoyi.education.service;

import org.ruoyi.education.domain.vo.EduCourseGraphVo;

/**
 * 课程知识图谱服务（DeepSeek 抽取 + MySQL JSON 存储）
 */
public interface IEduCourseGraphService {

    /** 查询课程图谱（未构建时返回带 status 的空壳） */
    EduCourseGraphVo getByCourse(Long courseId);

    /** 同步构建课程图谱：课程简介+知识点+知识库文档 → 实体/关系抽取 → 合并去重入库 */
    EduCourseGraphVo build(Long courseId);
}
