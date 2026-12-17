package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduQuestion;

/**
 * 练习题业务对象 edu_question
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduQuestion.class, reverseConvertGenerate = false)
public class EduQuestionBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    @NotNull(message = "课程不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long courseId;

    @NotNull(message = "题型不能为空", groups = { AddGroup.class, EditGroup.class })
    private Integer type;

    @NotBlank(message = "题干不能为空", groups = { AddGroup.class, EditGroup.class })
    private String title;

    private String optionsJson;

    @NotBlank(message = "参考答案不能为空", groups = { AddGroup.class, EditGroup.class })
    private String answer;

    private String analysis;

    private String starterCode;

    /**
     * 编程语言（c/cpp/java/python，默认c）
     */
    private String language;

    private String knowledgePoints;

    private Integer difficulty;

    private Integer status;

    /** 查询条件：题型 */
    private Integer queryType;

    /** 查询条件：知识点ID */
    private Long knowledgePointId;
}
