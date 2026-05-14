package org.ruoyi.chat.service.rag;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.chat.enums.ChatModeType;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.domain.KnowledgeFragment;
import org.ruoyi.domain.KnowledgeInfo;
import org.ruoyi.domain.bo.QueryVectorBo;
import org.ruoyi.domain.vo.ChatModelVo;
import org.ruoyi.domain.vo.DocumentChunk;
import org.ruoyi.domain.vo.KnowledgeInfoVo;
import org.ruoyi.mapper.KnowledgeFragmentMapper;
import org.ruoyi.mapper.KnowledgeInfoMapper;
import org.ruoyi.service.IChatModelService;
import org.ruoyi.service.ISearchService;
import org.ruoyi.service.VectorStoreService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RAG 向量检索服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements ISearchService {

    private final VectorStoreService vectorStoreService;
    private final KnowledgeFragmentMapper fragmentMapper;
    private final KnowledgeInfoMapper knowledgeInfoMapper;
    private final IChatModelService chatModelService;

    @Override
    public List<DocumentChunk> search(String query, String kid, int topK, double scoreThreshold) {
        if (StringUtils.isBlank(query) || StringUtils.isBlank(kid)) {
            return Collections.emptyList();
        }

        // 查询知识库信息
        KnowledgeInfo knowledgeInfo = knowledgeInfoMapper.selectOne(
                Wrappers.<KnowledgeInfo>lambdaQuery().eq(KnowledgeInfo::getKid, kid));
        if (knowledgeInfo == null) {
            log.warn("知识库不存在: kid={}", kid);
            return Collections.emptyList();
        }

        // 获取向量模型配置
        ChatModelVo embeddingModel = getEmbeddingModel(knowledgeInfo.getEmbeddingModelName());
        if (embeddingModel == null) {
            log.warn("未找到可用的向量化模型，降级为本地关键词检索");
            return localSearch(query, kid, topK);
        }

        // 向量检索
        try {
            QueryVectorBo queryBo = new QueryVectorBo();
            queryBo.setQuery(query);
            queryBo.setKid(kid);
            queryBo.setMaxResults(topK);
            queryBo.setVectorModelName(knowledgeInfo.getVectorModelName());
            queryBo.setEmbeddingModelName(knowledgeInfo.getEmbeddingModelName());
            queryBo.setApiKey(embeddingModel.getApiKey());
            queryBo.setBaseUrl(embeddingModel.getApiHost());

            List<String> matchedContents = vectorStoreService.getQueryVector(queryBo);
            if (matchedContents == null || matchedContents.isEmpty()) {
                return Collections.emptyList();
            }

            // 通过内容反查知识片段，获取 docId 等元信息
            List<DocumentChunk> chunks = new ArrayList<>();
            for (int i = 0; i < matchedContents.size(); i++) {
                String content = matchedContents.get(i);
                KnowledgeFragment fragment = fragmentMapper.selectOne(
                        Wrappers.<KnowledgeFragment>lambdaQuery()
                                .eq(KnowledgeFragment::getKid, kid)
                                .eq(KnowledgeFragment::getContent, content)
                                .last("LIMIT 1"));

                DocumentChunk chunk = DocumentChunk.builder()
                        .content(content)
                        .score(1.0 - (i * 0.1))
                        .docId(fragment != null ? fragment.getDocId() : "unknown")
                        .fid(fragment != null ? fragment.getFid() : null)
                        .build();
                chunks.add(chunk);
            }
            return chunks;
        } catch (Exception e) {
            log.error("向量检索失败，降级为本地检索: {}", e.getMessage());
            return localSearch(query, kid, topK);
        }
    }

    /**
     * 本地关键词检索（降级方案）
     */
    private List<DocumentChunk> localSearch(String query, String kid, int topK) {
        List<KnowledgeFragment> fragments = fragmentMapper.selectList(
                Wrappers.<KnowledgeFragment>lambdaQuery()
                        .eq(KnowledgeFragment::getKid, kid)
                        .last("LIMIT " + (topK * 3)));

        if (fragments.isEmpty()) {
            return Collections.emptyList();
        }

        // 简单关键词匹配评分
        String lowerQuery = query.toLowerCase();
        return fragments.stream()
                .map(f -> {
                    String content = f.getContent().toLowerCase();
                    double score = calculateKeywordScore(lowerQuery, content);
                    return DocumentChunk.builder()
                            .docId(f.getDocId())
                            .fid(f.getFid())
                            .content(f.getContent())
                            .score(score)
                            .build();
                })
                .filter(c -> c.getScore() > 0)
                .sorted(Comparator.comparingDouble(DocumentChunk::getScore).reversed())
                .limit(topK)
                .collect(Collectors.toList());
    }

    private double calculateKeywordScore(String query, String content) {
        if (content.contains(query)) {
            return 0.9;
        }
        String[] words = query.split("\\s+");
        long matchCount = Arrays.stream(words)
                .filter(content::contains)
                .count();
        return words.length > 0 ? (double) matchCount / words.length * 0.7 : 0;
    }

    private ChatModelVo getEmbeddingModel(String embeddingModelName) {
        if (StringUtils.isNotBlank(embeddingModelName)) {
            ChatModelVo model = chatModelService.selectModelByName(embeddingModelName);
            if (model != null) {
                return model;
            }
        }
        return chatModelService.selectModelByCategoryWithHighestPriority(ChatModeType.VECTOR.getCode());
    }
}
