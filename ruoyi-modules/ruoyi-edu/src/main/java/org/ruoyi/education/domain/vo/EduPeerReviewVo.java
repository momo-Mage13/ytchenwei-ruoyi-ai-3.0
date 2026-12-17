package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/** 同伴评审单视图 */
@Data
public class EduPeerReviewVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long projectId;
    private String projectName;
    private Long reviewerId;
    private String reviewerName;
    private Long revieweeId;
    private String revieweeName;
    private Long deliverableId;
    private String deliverableTitle;
    private BigDecimal overallScore;
    private String comment;
    /** 0待提交 1已提交 2已抽检 */
    private Integer status;
    private List<Item> items;
    private Date createTime;

    @Data
    public static class Item implements Serializable {
        private String criterion;
        private BigDecimal score;
        private String comment;
    }
}
