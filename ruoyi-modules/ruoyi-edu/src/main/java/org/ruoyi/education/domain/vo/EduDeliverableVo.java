package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/** 项目成果视图 */
@Data
public class EduDeliverableVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long projectId;
    private String projectName;
    private Long studentId;
    private String studentName;
    private String title;
    /** work / report / code */
    private String deliverableType;
    private Long attachmentId;
    private String description;
    /** 0 课程内 1 公开作品集 */
    private Integer visibility;
    /** 平均同伴评分 */
    private BigDecimal avgScore;
    private Date createTime;
}
