package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduAnswerRecord;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 选择题作答记录视图对象
 */
@Data
@AutoMapper(target = EduAnswerRecord.class)
public class EduAnswerRecordVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private Long courseId;

    private Long questionId;

    private String answer;

    private Integer isCorrect;

    private BigDecimal score;

    private Date answerTime;
}
