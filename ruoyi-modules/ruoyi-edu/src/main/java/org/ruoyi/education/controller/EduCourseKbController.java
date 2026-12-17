package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.education.service.IEduCourseKbService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 课程知识库（懒初始化 + 文档同步入库，供答疑检索与图谱构建）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/courseKb")
public class EduCourseKbController {

    private final IEduCourseKbService courseKbService;

    @SaCheckPermission("education:courseKb:manage")
    @GetMapping("/{courseId}")
    public R<Map<String, Object>> info(@NotNull(message = "课程ID不能为空") @PathVariable Long courseId) {
        return R.ok(courseKbService.kbInfo(courseId));
    }

    @SaCheckPermission("education:courseKb:manage")
    @Log(title = "课程知识库", businessType = BusinessType.IMPORT)
    @PostMapping("/{courseId}/sync")
    public R<Void> sync(@NotNull(message = "课程ID不能为空") @PathVariable Long courseId,
                        @RequestParam("file") MultipartFile file) {
        courseKbService.syncDocument(courseId, file);
        return R.ok();
    }
}
