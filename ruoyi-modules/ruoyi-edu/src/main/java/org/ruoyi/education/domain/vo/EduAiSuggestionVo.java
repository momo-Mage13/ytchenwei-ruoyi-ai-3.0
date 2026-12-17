package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * AI 建议记录视图对象
 */
@Data
public class EduAiSuggestionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private String role;

    private Long courseId;

    /** explain讲解/suggest建议/socratic研讨 */
    private String type;

    private Long bizId;

    private String question;

    private String answer;

    private Date createTime;
}
