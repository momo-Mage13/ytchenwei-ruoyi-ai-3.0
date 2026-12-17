package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 评审分项 edu_peer_review_item
 */
@Data
@TableName("edu_peer_review_item")
public class EduPeerReviewItem implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long reviewId;

    /** 完整性 / 规范性 / 创新性 */
    private String criterion;

    private BigDecimal score;

    private String comment;
}
