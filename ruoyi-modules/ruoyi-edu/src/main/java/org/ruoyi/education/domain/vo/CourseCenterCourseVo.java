package org.ruoyi.education.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 学生课程中心课程卡片视图（课程信息 + 资料/作业计数 + 知识库/图谱状态）
 */
@Data
public class CourseCenterCourseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String courseName;

    private String courseCode;

    private String courseCategory;

    private String teacher;

    private Integer courseHour;

    /** 课程简介（截断展示） */
    private String courseIntro;

    /** 配套资料数 */
    private Long materialCount;

    /** 已发布作业数 */
    private Long homeworkCount;

    /** 课程知识库ID（供答疑入口跳转） */
    private Long knowledgeId;

    /** 知识库名称 */
    private String kbName;

    /** 知识图谱状态 0未构建 1构建中 2就绪 3失败 */
    private String graphStatus;

    /** 选课时间 */
    private Date enrollTime;
}
