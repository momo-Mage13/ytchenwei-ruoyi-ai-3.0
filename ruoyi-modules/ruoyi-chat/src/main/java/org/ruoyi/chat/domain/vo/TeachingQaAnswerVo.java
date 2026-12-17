package org.ruoyi.chat.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class TeachingQaAnswerVo {

    /**
     * 模型回答
     */
    private String answer;

    /**
     * 检索到的知识片段（用于前端展示来源）
     */
    private List<String> references;

    /**
     * 会话ID
     */
    private Long sessionId;
}
