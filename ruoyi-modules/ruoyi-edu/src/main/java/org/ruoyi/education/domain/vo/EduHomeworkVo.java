package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduHomework;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 编程作业视图对象
 */
@Data
@AutoMapper(target = EduHomework.class)
public class EduHomeworkVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long courseId;

    private String title;

    private String description;

    private String starterCode;

    private String knowledgePoints;

    private Date startTime;

    private Date deadline;

    private Integer status;

    private Date createTime;

    private Date updateTime;

    /**
     * 编程语言（c/cpp/java/python，默认c）
     */
    private String language;

    /** 作业要求附件ID串（逗号分隔） */
    private String attachmentIds;
}
