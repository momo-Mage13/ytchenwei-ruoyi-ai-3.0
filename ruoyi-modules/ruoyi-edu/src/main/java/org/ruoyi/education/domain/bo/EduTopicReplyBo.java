package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 议题回复业务对象
 */
@Data
public class EduTopicReplyBo {

    @NotNull(message = "议题不能为空")
    private Long topicId;

    @NotBlank(message = "回复内容不能为空")
    private String content;
}
