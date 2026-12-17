package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduTrainingStage;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 实训关卡视图对象（学生工作台可见：不含任何用例期望输出）
 */
@Data
@AutoMapper(target = EduTrainingStage.class)
public class EduTrainingStageVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long trainingId;

    private String name;

    private String description;

    private String guidance;

    private String starterCode;

    /**
     * 编程语言（c/cpp/java/python，默认c）
     */
    private String language;

    private String knowledgePoints;

    private Integer passScore;

    private Integer sortOrder;

    private Integer status;

    private Date updateTime;
}
