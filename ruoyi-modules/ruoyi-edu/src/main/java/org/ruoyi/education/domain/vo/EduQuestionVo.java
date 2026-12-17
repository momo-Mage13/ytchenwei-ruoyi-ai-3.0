package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduQuestion;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 练习题视图对象（answer/analysis 是否下发由服务层控制：练习作答前不下发）
 */
@Data
@AutoMapper(target = EduQuestion.class)
public class EduQuestionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long courseId;

    private Integer type;

    private String title;

    private String optionsJson;

    private String answer;

    private String analysis;

    private String starterCode;

    /**
     * 编程语言（c/cpp/java/python，默认c）
     */
    private String language;

    private String knowledgePoints;

    private Integer difficulty;

    private Integer status;

    private Date createTime;
}
