package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 随堂测验题目关联 edu_quiz_question
 */
@Data
@TableName("edu_quiz_question")
public class EduQuizQuestion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 测验ID */
    private Long quizId;

    /** 题目ID */
    private Long questionId;

    /** 排序 */
    private Integer sort;
}
