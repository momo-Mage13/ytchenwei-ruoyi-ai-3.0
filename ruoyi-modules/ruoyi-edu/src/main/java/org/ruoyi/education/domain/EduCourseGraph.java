package org.ruoyi.education.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;
import java.util.Date;

/**
 * 课程知识图对象 edu_course_graph（DeepSeek 抽取实体关系，JSON 存储，G6 渲染）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_course_graph")
public class EduCourseGraph extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id")
    private Long id;

    /** 课程ID（唯一） */
    private Long courseId;

    /** 状态 0未构建 1构建中 2就绪 3失败 */
    private String status;

    /** 节点JSON数组 [{id,label,type,description}] */
    private String nodes;

    /** 边JSON数组 [{source,target,label,weight}] */
    private String edges;

    /** 实体数 */
    private Integer entityCount;

    /** 关系数 */
    private Integer relationCount;

    /** 最近构建时间 */
    private Date buildTime;

    /** 失败原因 */
    private String errorMsg;
}
