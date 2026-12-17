package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/** 学业预警视图 */
@Data
public class EduRiskFlagVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseName;
    /** late / decline / absent / fail */
    private String riskType;
    /** 1-3 */
    private Integer level;
    private String detail;
    /** 0关注 1已约谈 2已解除 */
    private Integer status;
    private Date detectedTime;
}
