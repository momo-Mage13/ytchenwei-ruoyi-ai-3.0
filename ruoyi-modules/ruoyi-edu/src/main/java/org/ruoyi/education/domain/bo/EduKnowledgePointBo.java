package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduKnowledgePoint;

/**
 * 知识点业务对象 edu_knowledge_point
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduKnowledgePoint.class, reverseConvertGenerate = false)
public class EduKnowledgePointBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    @NotNull(message = "课程不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long courseId;

    @NotBlank(message = "知识点名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    private String category;

    private Integer sortOrder;

    private Integer status;
}
