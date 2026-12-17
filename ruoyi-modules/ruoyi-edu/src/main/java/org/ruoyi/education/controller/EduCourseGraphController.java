package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.education.domain.vo.EduCourseGraphVo;
import org.ruoyi.education.service.IEduCourseGraphService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 课程知识图谱（DeepSeek 抽取 + G6 可视化）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/courseGraph")
public class EduCourseGraphController {

    private final IEduCourseGraphService graphService;

    @SaCheckPermission("education:courseGraph:manage")
    @GetMapping("/{courseId}")
    public R<EduCourseGraphVo> get(@NotNull(message = "课程ID不能为空") @PathVariable Long courseId) {
        return R.ok(graphService.getByCourse(courseId));
    }

    @SaCheckPermission("education:courseGraph:manage")
    @Log(title = "课程知识图谱", businessType = BusinessType.INSERT)
    @PostMapping("/build/{courseId}")
    public R<EduCourseGraphVo> build(@NotNull(message = "课程ID不能为空") @PathVariable Long courseId) {
        return R.ok(graphService.build(courseId));
    }
}
