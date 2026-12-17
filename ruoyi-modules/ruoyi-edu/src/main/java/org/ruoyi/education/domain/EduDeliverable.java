package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 项目成果 edu_deliverable
 */
@Data
@TableName("edu_deliverable")
public class EduDeliverable implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long projectId;

    private Long studentId;

    private String title;

    /** work / report / code */
    private String deliverableType;

    private Long attachmentId;

    private String description;

    /** 0 课程内 1 公开作品集 */
    private Integer visibility;

    private Date createTime;
}
