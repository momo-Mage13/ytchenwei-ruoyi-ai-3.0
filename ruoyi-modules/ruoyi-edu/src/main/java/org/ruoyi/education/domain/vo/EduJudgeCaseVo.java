package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduJudgeCase;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 测试用例视图对象（仅教师端接口返回；含期望输出）
 */
@Data
@AutoMapper(target = EduJudgeCase.class)
public class EduJudgeCaseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Integer bizType;

    private Long bizId;

    private String name;

    private String inputText;

    private String expectedOutput;

    private BigDecimal scoreWeight;

    private Integer sortOrder;

    private Integer status;

    private Date createTime;
}
