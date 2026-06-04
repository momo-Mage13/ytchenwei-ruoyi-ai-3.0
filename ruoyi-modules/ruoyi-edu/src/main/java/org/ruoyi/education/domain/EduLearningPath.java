package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学习路径对象 edu_learning_path
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_learning_path")
public class EduLearningPath extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 学习路径名称
     */
    private String pathName;

    /**
     * 学习路径数据(JSON格式)
     */
    private String pathData;

    /**
     * 当前学习步骤
     */
    private Integer currentStep;

    /**
     * 总步骤数
     */
    private Integer totalSteps;

    /**
     * 学习进度(百分比)
     */
    private BigDecimal progress;

    /**
     * 是否AI生成(0否 1是)
     */
    private Integer aiGenerated;

    /**
     * 状态(0进行中 1已完成 2已暂停)
     */
    private String status;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 备注
     */
    private String remark;
}
