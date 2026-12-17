package org.ruoyi.education.service;

import org.ruoyi.domain.vo.KnowledgeInfoVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 课程知识库服务（懒初始化 + 资料同步入库）
 */
public interface IEduCourseKbService {

    /** 确保课程已绑定知识库（无则创建），返回知识库信息 */
    KnowledgeInfoVo ensureKnowledgeBase(Long courseId);

    /** 课程知识库概况（元信息 + 文档数/片段数） */
    Map<String, Object> kbInfo(Long courseId);

    /** 按知识库ID查询元信息（不存在返回null） */
    KnowledgeInfoVo kbLookup(Long knowledgeId);

    /** 上传文档到课程知识库（解析分块入库，供答疑检索与图谱构建） */
    void syncDocument(Long courseId, MultipartFile file);
}
