package org.ruoyi.system.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.ruoyi.common.core.validate.AddGroup;
import org.ruoyi.common.core.validate.EditGroup;
import org.ruoyi.core.domain.BaseEntity;
import org.ruoyi.system.domain.EduCourse;

/**
 * 课程业务对象 edu_course
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = EduCourse.class, reverseConvertGenerate = false)
public class EduCourseBo extends BaseEntity {

    /**
     * 主键ID
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 课程名称
     */
    @NotBlank(message = "课程名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String courseName;

    /**
     * 课程编号（唯一）
     */
    @NotBlank(message = "课程编号不能为空", groups = { AddGroup.class, EditGroup.class })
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

}
