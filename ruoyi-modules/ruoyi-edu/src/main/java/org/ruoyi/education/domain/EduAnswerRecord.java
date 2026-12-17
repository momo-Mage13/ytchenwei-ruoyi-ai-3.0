package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 选择题作答记录对象 edu_answer_record
 */
@Data
@TableName("edu_answer_record")
public class EduAnswerRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 作答人用户ID */
    private Long userId;

    /** 课程ID */
    private Long courseId;

    /** 题目ID */
    private Long questionId;

    /** 学生答案 */
    private String answer;

    /** 是否正确 0错 1对 */
    private Integer isCorrect;

    /** 得分 */
    private BigDecimal score;

    /** 作答时间 */
    private Date answerTime;
}
