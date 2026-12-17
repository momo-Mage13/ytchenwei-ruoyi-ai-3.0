package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * AI 建议记录对象 edu_ai_suggestion
 */
@Data
@TableName("edu_ai_suggestion")
public class EduAiSuggestion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 角色 student/teacher */
    private String role;

    /** 课程ID */
    private Long courseId;

    /** 类型 explain讲解/suggest建议/socratic研讨 */
    private String type;

    /** 关联业务ID */
    private Long bizId;

    /** 用户提问 */
    private String question;

    /** AI回复 */
    private String answer;

    /** 创建时间 */
    private Date createTime;
}
