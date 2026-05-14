package org.ruoyi.service;

/**
 * RAG 知识增强问答服务
 */
public interface IRagQaService {

    /**
     * 基于知识库的 RAG 问答
     *
     * @param question 用户问题
     * @param kid      知识库ID
     * @param model    模型名称
     * @return 模型生成的回答
     */
    String answer(String question, String kid, String model);
}
