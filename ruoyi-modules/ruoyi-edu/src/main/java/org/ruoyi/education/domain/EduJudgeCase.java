package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 统一测试用例对象 edu_judge_case（biz_type: 2作业 3练习编程题 4实训关卡；expected_output 严禁下发学生端）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_judge_case")
public class EduJudgeCase extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 业务类型 2作业 3练习编程题 4实训关卡 */
    private Integer bizType;

    /** 业务ID（作业ID/题目ID/关卡ID） */
    private Long bizId;

    /** 用例名称 */
    private String name;

    /** 输入（作为运行时stdin注入） */
    private String inputText;

    /** 期望输出（与运行stdout做trim比对） */
    private String expectedOutput;

    /** 得分权重 */
    private BigDecimal scoreWeight;

    /** 排序 */
    private Integer sortOrder;

    /** 状态 0停用 1启用 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;
}
