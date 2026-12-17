package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduCodeSubmission;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 代码提交记录视图对象（学习档案记录；本人或教师可见）
 */
@Data
@AutoMapper(target = EduCodeSubmission.class)
public class EduCodeSubmissionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private String userName;

    private Long courseId;

    private Integer bizType;

    private Long bizId;

    private String bizName;

    private String code;

    private String language;

    private String compileLog;

    private String judgeJson;

    private BigDecimal objectiveScore;

    private BigDecimal aiScore;

    private String aiComment;

    private BigDecimal finalScore;

    private BigDecimal teacherScore;

    private String teacherComment;

    private Integer status;

    /** 提交附件ID串（逗号分隔） */
    private String attachmentIds;

    private Date submitTime;

    private Date reviewTime;
}
