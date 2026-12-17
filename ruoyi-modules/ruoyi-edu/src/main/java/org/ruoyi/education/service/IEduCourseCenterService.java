package org.ruoyi.education.service;

import org.ruoyi.education.domain.vo.CourseCenterCourseVo;

import java.util.Map;

/**
 * 学生课程中心：以课程为中心聚合资料/知识库/图谱/作业
 */
public interface IEduCourseCenterService {

    /** 我选修的课程列表（含资料数/作业数/知识库/图谱状态） */
    java.util.List<CourseCenterCourseVo> myCourses();

    /** 课程详情聚合：课程信息+配套资料+知识图谱+作业列表+知识库概况 */
    Map<String, Object> myCourseDetail(Long courseId);
}
