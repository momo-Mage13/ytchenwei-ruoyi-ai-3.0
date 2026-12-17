package org.ruoyi.system.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 课程对象 edu_course
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "edu_course", autoResultMap = true)
public class EduCourse extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 课程编号（唯一）
     */
    private String courseCode;

    /**
     * 课程简介
     */
    private String courseIntro;

    /**
     * 课程分类
     */
    private String courseCategory;

    /**
     * 难度 1-初级 2-中级 3-高级
     */
    private Integer difficulty;

    /**
     * 授课教师
     */
    private String teacher;

    /**
     * 学时
     */
    private Integer courseHour;

    /**
     * 封面图 URL
     */
    private String courseCover;

    /**
     * 课程目标
     */
    private String courseTarget;

    /**
     * 课程内容
     */
    private String courseContent;

    /**
     * AI 生成的大纲（JSON格式）
     */
    private String aiOutline;

    /**
     * 状态 0-草稿 1-已发布 2-下架
     */
    private String status;

    /**
     * 课程知识库ID（knowledge_info.id，懒初始化）
     */
    private Long knowledgeId;

    /**
     * 逻辑删除 0-未删除 1-已删除
     */
    @TableLogic
    private Integer isDeleted;

}
