package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 随堂测验作答 edu_quiz_answer
 */
@Data
@TableName("edu_quiz_answer")
public class EduQuizAnswer implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 测验ID */
    private Long quizId;

    /** 题目ID */
    private Long questionId;

    /** 学生用户ID */
    private Long userId;

    /** 学生作答 */
    private String answer;

    /** 是否正确 0否 1是 */
    private Integer isCorrect;

    /** 提交时间 */
    private Date submitTime;
}
