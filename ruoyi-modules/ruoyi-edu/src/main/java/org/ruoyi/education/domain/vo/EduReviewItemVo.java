package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduReviewItem;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 学习复盘条目视图对象 edu_review_item
 */
@Data
@AutoMapper(target = EduReviewItem.class)
public class EduReviewItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 学生用户ID */
    private Long studentId;

    /** 课程ID */
    private Long courseId;

    /** 来源类型 */
    private String sourceType;

    /** 来源题目/作业/实训ID */
    private Long sourceId;

    /** 知识点ID */
    private Long knowledgePointId;

    /** 学生错误作答 */
    private String wrongAnswer;

    /** 参考答案 */
    private String correctAnswer;

    /** 解析/错误归因 */
    private String analysis;

    /** 状态 0待补强 1已掌握 */
    private Integer status;

    /** 掌握通过时间 */
    private Date masteredTime;

    /** 创建时间 */
    private Date createTime;
}
