package org.ruoyi.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * RAG 检索命中的文档片段
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DocumentChunk {

    /**
     * 来源文档ID
     */
    private String docId;

    /**
     * 知识片段ID
     */
    private String fid;

    /**
     * 片段原文
     */
    private String content;

    /**
     * 相似度分数
     */
    private double score;

    /**
     * 附加元数据（标题、页码等）
     */
    private Map<String, String> metadata;
}
