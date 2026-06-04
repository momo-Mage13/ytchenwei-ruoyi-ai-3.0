package org.ruoyi.education.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduLearningPath;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学习路径视图对象 edu_learning_path
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = EduLearningPath.class)
public class EduLearningPathVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ExcelProperty(value = "主键ID")
    private Long id;

    /**
     * 学生ID
     */
    @ExcelProperty(value = "学生ID")
    private Long studentId;

    /**
     * 学生姓名
     */
    @ExcelProperty(value = "学生姓名")
    private String studentName;

    /**
     * 课程ID
     */
    @ExcelProperty(value = "课程ID")
    private Long courseId;

    /**
     * 课程名称
     */
    @ExcelProperty(value = "课程名称")
    private String courseName;

    /**
     * 学习路径名称
     */
    @ExcelProperty(value = "学习路径名称")
    private String pathName;

    /**
     * 学习路径数据(JSON格式)
     */
    private String pathData;

    /**
     * 当前学习步骤
     */
    @ExcelProperty(value = "当前步骤")
    private Integer currentStep;

    /**
     * 总步骤数
     */
    @ExcelProperty(value = "总步骤数")
    private Integer totalSteps;

    /**
     * 学习进度(百分比)
     */
    @ExcelProperty(value = "学习进度")
    private BigDecimal progress;

    /**
     * 是否AI生成(0否 1是)
     */
    @ExcelProperty(value = "AI生成")
    private Integer aiGenerated;

    /**
     * 状态(0进行中 1已完成 2已暂停)
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 开始时间
     */
    @ExcelProperty(value = "开始时间")
    private LocalDateTime startTime;

    /**
     * 完成时间
     */
    @ExcelProperty(value = "完成时间")
    private LocalDateTime completeTime;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;
}
