package org.ruoyi.system.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.ruoyi.system.domain.EduCourse;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 课程视图对象 edu_course
 *
 * @author 田逸飞
 * @date 2026-04-17
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = EduCourse.class)
public class EduCourseVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ExcelProperty(value = "课程ID")
    private Long id;

    /**
     * 课程名称
     */
    @ExcelProperty(value = "课程名称")
    private String courseName;

    /**
     * 课程编号
     */
    @ExcelProperty(value = "课程编号")
    private String courseCode;

    /**
     * 课程简介
     */
    @ExcelProperty(value = "课程简介")
    private String courseIntro;

    /**
     * 课程分类
     */
    @ExcelProperty(value = "课程分类")
    private String courseCategory;

    /**
     * 难度 1-初级 2-中级 3-高级
     */
    @ExcelProperty(value = "难度")
    private Integer difficulty;

    /**
     * 授课教师
     */
    @ExcelProperty(value = "授课教师")
    private String teacher;

    /**
     * 学时
     */
    @ExcelProperty(value = "学时")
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
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 课程知识库ID（knowledge_info.id，懒初始化）
     */
    private Long knowledgeId;

    /**
     * 创建人
     */
    @ExcelProperty(value = "创建人")
    private String createBy;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ExcelProperty(value = "更新时间")
    private Date updateTime;

}
