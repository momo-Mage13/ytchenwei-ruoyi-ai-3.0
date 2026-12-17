package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.ruoyi.system.domain.EduStudent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 课程选课管理（教师维护学生名单）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/courseEnrollment")
public class EduCourseEnrollmentController {

    private final IEduEnrollmentService enrollmentService;

    @SaCheckPermission("education:courseEnrollment:list")
    @GetMapping("/list/{courseId}")
    public R<List<EduStudent>> list(@NotNull(message = "课程ID不能为空") @PathVariable Long courseId) {
        return R.ok(enrollmentService.courseStudents(courseId));
    }

    @SaCheckPermission("education:courseEnrollment:list")
    @GetMapping("/addable/{courseId}")
    public R<List<EduStudent>> addable(@NotNull(message = "课程ID不能为空") @PathVariable Long courseId) {
        return R.ok(enrollmentService.addableStudents(courseId));
    }

    @SaCheckPermission("education:courseEnrollment:add")
    @Log(title = "课程选课", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public R<Void> add(@RequestBody EnrollBody body) {
        enrollmentService.addStudents(body.getCourseId(), body.getStudentIds());
        return R.ok();
    }

    @SaCheckPermission("education:courseEnrollment:remove")
    @Log(title = "课程选课", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    public R<Void> remove(@RequestBody EnrollBody body) {
        enrollmentService.removeStudents(body.getCourseId(), body.getStudentIds());
        return R.ok();
    }

    @lombok.Data
    public static class EnrollBody {
        @NotNull(message = "课程ID不能为空")
        private Long courseId;

        @NotEmpty(message = "学生不能为空")
        private List<Long> studentIds;
    }
}
