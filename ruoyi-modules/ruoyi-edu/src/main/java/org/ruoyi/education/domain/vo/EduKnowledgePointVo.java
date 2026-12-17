package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduKnowledgePoint;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 知识点视图对象
 */
@Data
@AutoMapper(target = EduKnowledgePoint.class)
public class EduKnowledgePointVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long courseId;

    private String name;

    private String category;

    private Integer sortOrder;

    private Integer status;

    private Date createTime;
}
