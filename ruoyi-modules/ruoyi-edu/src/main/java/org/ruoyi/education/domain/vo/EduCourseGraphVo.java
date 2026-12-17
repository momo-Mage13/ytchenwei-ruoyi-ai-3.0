package org.ruoyi.education.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.education.domain.EduCourseGraph;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 课程知识图视图对象（nodes/edges 为 JSON 字符串，前端解析后交 G6 渲染）
 */
@Data
@AutoMapper(target = EduCourseGraph.class)
public class EduCourseGraphVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long courseId;

    /** 状态 0未构建 1构建中 2就绪 3失败 */
    private String status;

    /** 节点JSON数组 */
    private String nodes;

    /** 边JSON数组 */
    private String edges;

    private Integer entityCount;

    private Integer relationCount;

    private Date buildTime;

    private String errorMsg;
}
