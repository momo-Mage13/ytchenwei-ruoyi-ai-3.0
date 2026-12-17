package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.util.Date;

/**
 * 学习复盘条目对象 edu_review_item
 * <p>答错题目与未通过用例按知识点归档，掌握后移出待补强列表</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_review_item")
public class EduReviewItem extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 学生用户ID（sys_user.user_id） */
    private Long studentId;

    /** 课程ID */
    private Long courseId;

    /** 来源类型 question练习题/homework作业/training实训 */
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

    @TableLogic
    private Integer isDeleted;
}
