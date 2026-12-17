package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 议题回复视图对象
 */
@Data
public class EduTopicReplyVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long topicId;

    private Long replierId;

    /** student/teacher/ai */
    private String replierRole;

    /** 回复人显示名 */
    private String replierName;

    private String content;

    private Integer isAdopted;

    private Date createTime;
}
