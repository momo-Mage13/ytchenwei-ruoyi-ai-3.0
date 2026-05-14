package org.ruoyi.chat.service.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.request.ChatRequest;
import org.ruoyi.domain.vo.DocumentChunk;
import org.ruoyi.service.ILlmGatewayService;
import org.ruoyi.service.IRagQaService;
import org.ruoyi.service.ISearchService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * RAG 知识增强问答服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagQaServiceImpl implements IRagQaService {

    private final ILlmGatewayService llmGatewayService;
    private final ISearchService searchService;

    private static final int DEFAULT_TOP_K = 5;
    private static final double DEFAULT_SCORE_THRESHOLD = 0.5;

    @Override
    public String answer(String question, String kid, String model) {
        // 1. 向量检索相关文档片段
        List<DocumentChunk> chunks = searchService.search(question, kid, DEFAULT_TOP_K, DEFAULT_SCORE_THRESHOLD);
        log.info("RAG 检索完成: kid={}, 命中片段数={}", kid, chunks.size());

        // 2. 组装 RAG Prompt
        ChatRequest req = RagPromptBuilder.buildRagRequest(model, question, chunks, null);

        // 3. 调用模型生成回答
        return llmGatewayService.invoke(req, 120000L);
    }
}
