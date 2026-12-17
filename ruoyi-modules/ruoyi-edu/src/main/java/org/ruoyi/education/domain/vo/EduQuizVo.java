package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduQuiz;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 随堂测验视图对象 edu_quiz
 */
@Data
@AutoMapper(target = EduQuiz.class)
public class EduQuizVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 测验标题 */
    private String title;

    /** 说明 */
    private String description;

    /** 状态 0草稿 1已发布 2已结束 */
    private Integer status;

    /** 建议作答时长（分钟） */
    private Integer duration;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    /** 创建时间 */
    private Date createTime;

    /** 题目ID列表 */
    private List<Long> questionIds;

    /** 题目数量 */
    private Integer questionCount;

    /** 已作答人数 */
    private Long answeredCount;

    /** 本人是否已作答（学生端） */
    private Boolean submitted;

    /** 本人得分（学生端） */
    private Integer myScore;
}
