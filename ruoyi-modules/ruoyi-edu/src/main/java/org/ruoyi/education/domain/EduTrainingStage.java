package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 实训关卡对象 edu_training_stage（参考EduCoder闯关模型：分步任务+起始代码+通过分数）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_training_stage")
public class EduTrainingStage extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 实训ID */
    private Long trainingId;

    /** 关卡名称 */
    private String name;

    /** 任务描述（本关要完成什么） */
    private String description;

    /** 分步引导（实现思路提示，富文本） */
    private String guidance;

    /** 起始代码 */
    private String starterCode;

    /**
     * 编程语言（c/cpp/java/python，默认c）
     */
    private String language;

    /** 关联知识点ID（逗号分隔） */
    private String knowledgePoints;

    /** 通过分数（0-100，综合分达到即过关） */
    private Integer passScore;

    /** 排序（关卡顺序） */
    private Integer sortOrder;

    /** 状态 0停用 1启用 */
    private Integer status;

    @TableLogic
    private Integer isDeleted;
}
