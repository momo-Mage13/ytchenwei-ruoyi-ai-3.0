package org.ruoyi.education.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.education.domain.EduCourseMaterial;

/**
 * 课程配套资料业务对象 edu_course_material
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduCourseMaterial.class, reverseConvertGenerate = false)
public class EduCourseMaterialBo extends BaseEntity {

    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    @NotNull(message = "课程不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long courseId;

    /** 分类（courseware/lesson_plan/textbook/other） */
    private String category;

    @NotBlank(message = "资料标题不能为空", groups = { AddGroup.class, EditGroup.class })
    private String title;

    /** 附件ID（服务端由上传结果赋值） */
    private Long attachmentId;

    private Integer sort;
}
