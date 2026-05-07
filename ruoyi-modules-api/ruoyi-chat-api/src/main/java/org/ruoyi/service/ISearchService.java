package org.ruoyi.service;

import org.ruoyi.domain.vo.DocumentChunk;

import java.util.List;

/**
 * RAG 向量检索服务
 */
public interface ISearchService {

    /**
     * 根据查询文本检索相关文档片段
     *
     * @param query           用户原始问题
     * @param kid             知识库ID
     * @param topK            返回条数
     * @param scoreThreshold  最低相似度阈值
     * @return 命中的文档片段列表
     */
    List<DocumentChunk> search(String query, String kid, int topK, double scoreThreshold);
}
