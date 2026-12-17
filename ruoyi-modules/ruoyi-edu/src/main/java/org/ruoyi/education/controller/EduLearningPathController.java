package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.education.service.IEduLearningPathService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学习计划（学生端：AI生成 + 自动同步 + 手动打卡）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/learningPath")
public class EduLearningPathController {

    private final IEduLearningPathService learningPathService;

    /**
     * 我的计划列表（读取时自动按学习档案同步步骤状态）
     */
    @SaCheckPermission("education:learningPath:my")
    @GetMapping("/my")
    public R<List<Map<String, Object>>> my() {
        return R.ok(learningPathService.myPlans());
    }

    /**
     * 生成学习计划（从真实活动目录选材）
     */
    @SaCheckPermission("education:learningPath:my")
    @Log(title = "学习计划", businessType = BusinessType.INSERT)
    @PostMapping("/generate")
    public R<Map<String, Object>> generate(@RequestBody Map<String, Object> params) {
        Long courseId = Long.valueOf(String.valueOf(params.get("courseId")));
        Integer days = params.get("days") == null ? null : Integer.valueOf(String.valueOf(params.get("days")));
        return R.ok(learningPathService.generate(courseId, days));
    }

    /**
     * 手动打卡步骤（自动同步步骤由系统更新）
     */
    @SaCheckPermission("education:learningPath:my")
    @Log(title = "学习计划打卡", businessType = BusinessType.UPDATE)
    @PutMapping("/step/{id}/check")
    public R<Void> checkStep(@NotNull(message = "步骤不能为空") @PathVariable Long id) {
        return learningPathService.checkStep(id) ? R.ok() : R.fail();
    }

    /**
     * 删除我的计划
     */
    @SaCheckPermission("education:learningPath:my")
    @Log(title = "学习计划", businessType = BusinessType.DELETE)
    @DeleteMapping("/my/{id}")
    public R<Void> delete(@NotNull(message = "计划不能为空") @PathVariable Long id) {
        return learningPathService.deleteMyPlan(id) ? R.ok() : R.fail();
    }
}
