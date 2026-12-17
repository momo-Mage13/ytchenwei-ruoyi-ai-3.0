package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.education.domain.vo.CourseCenterCourseVo;
import org.ruoyi.education.service.IEduCourseCenterService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生课程中心（以课程为中心聚合资料/知识库/图谱/作业）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/courseCenter")
public class EduCourseCenterController {

    private final IEduCourseCenterService courseCenterService;

    @SaCheckPermission("education:course:my")
    @GetMapping("/my/list")
    public R<List<CourseCenterCourseVo>> myCourses() {
        return R.ok(courseCenterService.myCourses());
    }

    @SaCheckPermission("education:course:my")
    @GetMapping("/my/{courseId}")
    public R<Map<String, Object>> myCourseDetail(@NotNull(message = "课程ID不能为空") @PathVariable Long courseId) {
        return R.ok(courseCenterService.myCourseDetail(courseId));
    }
}
