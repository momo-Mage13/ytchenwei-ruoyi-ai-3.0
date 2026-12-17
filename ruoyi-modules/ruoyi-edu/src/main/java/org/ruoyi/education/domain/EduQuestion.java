package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 练习题对象 edu_question（1单选：即答即判；2编程题：走统一判分管线）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_question")
public class EduQuestion extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 题型 1单选题 2编程题 */
    private Integer type;

    /** 题干 */
    private String title;

    /** 选项（单选题JSON数组：["A. xxx","B. xxx"]） */
    private String optionsJson;

    /** 参考答案（单选题为选项值；编程题为要点说明） */
    private String answer;

    /** 解析 */
    private String analysis;

    /** 起始代码模板（编程题） */
    private String starterCode;

    /**
     * 编程语言（c/cpp/java/python，默认c）
     */
    private String language;

    /** 关联知识点ID（逗号分隔） */
    private String knowledgePoints;

    /** 难度 1-容易 2-中等 3-困难 */
    private Integer difficulty;

    /** 状态 0停用 1启用 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;
}
