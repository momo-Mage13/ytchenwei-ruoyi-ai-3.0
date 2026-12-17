package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 学业预警 edu_risk_flag
 */
@Data
@TableName("edu_risk_flag")
public class EduRiskFlag implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    private Long studentId;

    private Long courseId;

    /** late / decline / absent / fail */
    private String riskType;

    /** 1-3 */
    private Integer level;

    private String detail;

    /** 0关注 1已约谈 2已解除 */
    private Integer status;

    private Date detectedTime;
}
