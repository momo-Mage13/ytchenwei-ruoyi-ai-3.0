package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学生代码提交业务对象（作业/练习编程题/实训关卡共用）
 */
@Data
public class EduCodeSubmitBo {

    /** 课程ID */
    @NotNull(message = "课程不能为空")
    private Long courseId;

    /** 业务类型 2作业 3练习 4实训关卡 */
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    /** 业务ID（作业ID/题目ID/关卡ID） */
    @NotNull(message = "业务ID不能为空")
    private Long bizId;

    /** 提交代码 */
    @NotBlank(message = "代码不能为空")
    private String code;

    /** 提交附件ID串（逗号分隔，源码包/文档/截图；仅作业提交使用） */
    private String attachmentIds;
}
