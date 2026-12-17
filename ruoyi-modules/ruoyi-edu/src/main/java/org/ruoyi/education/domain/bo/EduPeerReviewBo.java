package org.ruoyi.education.domain.bo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 同伴评审 Bo */
@Data
public class EduPeerReviewBo {

    @NotNull(message = "项目不能为空")
    private Long projectId;

    @NotNull(message = "被评审人不能为空")
    private Long revieweeId;

    private Long deliverableId;

    private BigDecimal overallScore;

    private String comment;

    private List<Item> items;

    @Data
    public static class Item {
        private String criterion;
        private BigDecimal score;
        private String comment;
    }
}
