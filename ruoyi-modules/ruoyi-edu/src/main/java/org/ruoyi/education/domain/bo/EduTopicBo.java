package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 议题业务对象
 */
@Data
public class EduTopicBo {

    private Long id;

    @NotNull(message = "课程不能为空")
    private Long courseId;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;

    /** 是否匿名 */
    private Integer anonymous;

    /** 状态 0开放 1已采纳 2已关闭 */
    private Integer status;
}
