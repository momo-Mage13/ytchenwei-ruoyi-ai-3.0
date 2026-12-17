package org.ruoyi.education.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 成绩册导出行
 */
@Data
@ExcelIgnoreUnannotated
public class EduGradebookRowVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "排名")
    private Integer rank;

    @ExcelProperty(value = "学号")
    private String studentNo;

    @ExcelProperty(value = "姓名")
    private String name;

    @ExcelProperty(value = "班级")
    private String clazz;

    @ExcelProperty(value = "作业分")
    private BigDecimal homeworkScore;

    @ExcelProperty(value = "实训分")
    private BigDecimal trainingScore;

    @ExcelProperty(value = "练习分")
    private BigDecimal practiceScore;

    @ExcelProperty(value = "总评")
    private BigDecimal totalScore;
}
