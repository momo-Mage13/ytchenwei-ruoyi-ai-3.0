package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 课程知识点对象 edu_knowledge_point（练习题/实训关卡/诊断结果/学情聚合的统一纽带）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_knowledge_point")
public class EduKnowledgePoint extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID */
    private Long courseId;

    /** 知识点名称 */
    private String name;

    /** 分类（如：基础语法/数组/指针） */
    private String category;

    /** 排序 */
    private Integer sortOrder;

    /** 状态 0正常 1停用 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;
}
