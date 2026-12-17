package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduReviewItem;

/**
 * 学习复盘条目业务对象 edu_review_item
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduReviewItem.class, reverseConvertGenerate = false)
public class EduReviewItemBo extends BaseEntity {

    /** 主键 */
    private Long id;

    /** 学生用户ID */
    private Long studentId;

    /** 课程ID */
    @NotNull(message = "课程ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long courseId;

    /** 来源类型 */
    @NotBlank(message = "来源类型不能为空", groups = {AddGroup.class})
    @Size(max = 20, message = "来源类型长度不能超过20个字符")
    private String sourceType;

    /** 来源题目/作业/实训ID */
    @NotNull(message = "来源ID不能为空", groups = {AddGroup.class})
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
}
