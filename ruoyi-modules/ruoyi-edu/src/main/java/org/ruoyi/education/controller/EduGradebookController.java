package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.education.domain.bo.EduCourseGradeConfigBo;
import org.ruoyi.education.service.IEduGradebookService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 期末汇总（成绩册 + 按实训视图 + 权重配置 + 导出）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/gradebook")
public class EduGradebookController {

    private final IEduGradebookService gradebookService;

    /**
     * 成绩册总览（加权总评/排名/分布）
     */
    @SaCheckPermission("education:gradebook:list")
    @GetMapping("/view")
    public R<Map<String, Object>> view(@RequestParam Long courseId) {
        return R.ok(gradebookService.view(courseId));
    }

    /**
     * 按实训视图（期末实训汇总分析）
     */
    @SaCheckPermission("education:gradebook:list")
    @GetMapping("/trainingView")
    public R<Map<String, Object>> trainingView(@RequestParam Long courseId) {
        return R.ok(gradebookService.trainingView(courseId));
    }

    /**
     * 权重配置
     */
    @SaCheckPermission("education:gradebook:query")
    @GetMapping("/config")
    public R<Map<String, Object>> getConfig(@RequestParam Long courseId) {
        return R.ok(gradebookService.getConfig(courseId));
    }

    /**
     * 保存权重配置
     */
    @SaCheckPermission("education:gradebook:edit")
    @Log(title = "成绩权重配置", businessType = BusinessType.UPDATE)
    @PutMapping("/config")
    public R<Void> saveConfig(@RequestBody EduCourseGradeConfigBo bo) {
        gradebookService.saveConfig(bo);
        return R.ok();
    }

    /**
     * 导出成绩册Excel
     */
    @SaCheckPermission("education:gradebook:export")
    @Log(title = "成绩册", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(@RequestParam Long courseId, HttpServletResponse response) {
        gradebookService.export(courseId, response);
    }
}
