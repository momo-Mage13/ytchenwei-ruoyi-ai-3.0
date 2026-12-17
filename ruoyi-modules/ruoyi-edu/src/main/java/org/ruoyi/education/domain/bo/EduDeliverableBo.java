package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 项目成果 Bo */
@Data
public class EduDeliverableBo {

    @NotNull(message = "项目不能为空")
    private Long projectId;

    @NotBlank(message = "成果标题不能为空")
    private String title;

    /** work / report / code */
    private String deliverableType;

    private Long attachmentId;

    private String description;

    /** 0 课程内 1 公开作品集 */
    private Integer visibility;
}
