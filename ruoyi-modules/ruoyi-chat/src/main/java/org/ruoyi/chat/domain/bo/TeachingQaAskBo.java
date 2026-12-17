package org.ruoyi.chat.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TeachingQaAskBo {

    /**
     * 知识库ID（knowledge_info.id）
     */
    @NotBlank(message = "知识库ID不能为空")
    private String knowledgeId;

    /**
     * 学生问题
     */
    @NotBlank(message = "问题不能为空")
    private String question;

    /**
     * 检索条数，不传时使用知识库默认配置
     */
    private Integer topK;

    /**
     * 会话ID，不传则自动创建新会话。
     */
    private Long sessionId;
}
