package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.domain.vo.KnowledgeInfoVo;
import org.ruoyi.education.domain.EduCourseGraph;
import org.ruoyi.education.domain.EduCourseMaterial;
import org.ruoyi.education.domain.EduHomework;
import org.ruoyi.education.domain.vo.CourseCenterCourseVo;
import org.ruoyi.education.mapper.EduCourseGraphMapper;
import org.ruoyi.education.mapper.EduCourseMaterialMapper;
import org.ruoyi.education.mapper.EduHomeworkMapper;
import org.ruoyi.education.service.IEduCourseGraphService;
import org.ruoyi.education.service.IEduCourseKbService;
import org.ruoyi.education.service.IEduCourseMaterialService;
import org.ruoyi.education.service.IEduCourseCenterService;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.education.service.IEduHomeworkService;
import org.ruoyi.system.domain.EduCourse;
import org.ruoyi.system.mapper.EduCourseMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 学生课程中心聚合服务
 */
@RequiredArgsConstructor
@Service
public class EduCourseCenterServiceImpl implements IEduCourseCenterService {

    private final EduCourseMapper courseMapper;
    private final EduCourseMaterialMapper materialMapper;
    private final EduHomeworkMapper homeworkMapper;
    private final EduCourseGraphMapper graphMapper;
    private final IEduEnrollmentService enrollmentService;
    private final IEduCourseMaterialService materialService;
    private final IEduCourseGraphService graphService;
    private final IEduCourseKbService courseKbService;
    private final IEduHomeworkService homeworkService;

    @Override
    public List<CourseCenterCourseVo> myCourses() {
        List<Long> courseIds = enrollmentService.myCourseIds();
        if (courseIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<EduCourse> courses = courseMapper.selectByIds(courseIds);
        Map<Long, EduCourse> courseMap = courses.stream()
                .collect(Collectors.toMap(EduCourse::getId, Function.identity(), (a, b) -> a));
        List<CourseCenterCourseVo> result = new ArrayList<>();
        for (Long courseId : courseIds) {
            EduCourse course = courseMap.get(courseId);
            if (course == null) {
                continue;
            }
            CourseCenterCourseVo vo = new CourseCenterCourseVo();
            vo.setId(course.getId());
            vo.setCourseName(course.getCourseName());
            vo.setCourseCode(course.getCourseCode());
            vo.setCourseCategory(course.getCourseCategory());
            vo.setTeacher(course.getTeacher());
            vo.setCourseHour(course.getCourseHour());
            vo.setCourseIntro(StringUtils.substring(course.getCourseIntro(), 0, 120));
            vo.setMaterialCount(materialMapper.selectCount(
                    Wrappers.<EduCourseMaterial>lambdaQuery().eq(EduCourseMaterial::getCourseId, courseId)));
            vo.setHomeworkCount(homeworkMapper.selectCount(
                    Wrappers.<EduHomework>lambdaQuery()
                            .eq(EduHomework::getCourseId, courseId)
                            .eq(EduHomework::getStatus, 1)));
            vo.setKnowledgeId(course.getKnowledgeId());
            if (course.getKnowledgeId() != null) {
                KnowledgeInfoVo kb = courseKbService.kbLookup(course.getKnowledgeId());
                if (kb != null) {
                    vo.setKbName(kb.getKname());
                }
            }
            EduCourseGraph graph = graphMapper.selectOne(
                    Wrappers.<EduCourseGraph>lambdaQuery().eq(EduCourseGraph::getCourseId, courseId));
            vo.setGraphStatus(graph == null ? "0" : graph.getStatus());
            result.add(vo);
        }
        return result;
    }

    @Override
    public Map<String, Object> myCourseDetail(Long courseId) {
        enrollmentService.checkEnrolled(courseId);
        EduCourse course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new ServiceException("课程不存在");
        }
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("courseId", course.getId());
        detail.put("courseName", course.getCourseName());
        detail.put("courseCode", course.getCourseCode());
        detail.put("courseCategory", course.getCourseCategory());
        detail.put("teacher", course.getTeacher());
        detail.put("courseHour", course.getCourseHour());
        detail.put("courseIntro", course.getCourseIntro());
        detail.put("courseTarget", course.getCourseTarget());
        detail.put("knowledgeId", course.getKnowledgeId());
        detail.put("materials", materialService.listByCourse(courseId));
        detail.put("graph", graphService.getByCourse(courseId));
        detail.put("homework", homeworkService.myList(courseId));
        detail.put("kb", courseKbService.kbInfo(courseId));
        return detail;
    }
}
