package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 议题视图对象
 */
@Data
public class EduTopicVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long courseId;

    private String courseName;

    /** 发起人ID */
    private Long studentId;

    /** 发起人姓名（匿名为空） */
    private String studentName;

    private String title;

    private String content;

    private Integer anonymous;

    /** 状态 0开放 1已采纳 2已关闭 */
    private Integer status;

    private Integer replyCount;

    private Date createTime;
}
