package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 同伴评审单 edu_peer_review
 */
@Data
@TableName("edu_peer_review")
public class EduPeerReview implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long projectId;

    private Long reviewerId;

    private Long revieweeId;

    private Long deliverableId;

    private BigDecimal overallScore;

    private String comment;

    /** 0待提交 1已提交 2已抽检 */
    private Integer status;

    private Date createTime;
}
