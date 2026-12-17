package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.education.service.IEduAnalyticsService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学情分析（教师班级视图 + 学生成长档案）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/analytics")
public class EduAnalyticsController {

    private final IEduAnalyticsService analyticsService;

    /**
     * 班级总览
     */
    @SaCheckPermission("education:analytics:list")
    @GetMapping("/classOverview")
    public R<Map<String, Object>> classOverview(@RequestParam Long courseId) {
        return R.ok(analyticsService.classOverview(courseId));
    }

    /**
     * 知识点掌握度（薄弱在前）
     */
    @SaCheckPermission("education:analytics:list")
    @GetMapping("/knowledgeMastery")
    public R<List<Map<String, Object>>> knowledgeMastery(@RequestParam Long courseId) {
        return R.ok(analyticsService.knowledgeMastery(courseId));
    }

    /**
     * 活动进度（实训关卡/作业/练习）
     */
    @SaCheckPermission("education:analytics:list")
    @GetMapping("/activityProgress")
    public R<Map<String, Object>> activityProgress(@RequestParam Long courseId) {
        return R.ok(analyticsService.activityProgress(courseId));
    }

    /**
     * 提交趋势
     */
    @SaCheckPermission("education:analytics:list")
    @GetMapping("/trend")
    public R<List<Map<String, Object>>> trend(@RequestParam Long courseId,
                                              @RequestParam(required = false) Integer days) {
        return R.ok(analyticsService.trend(courseId, days));
    }

    /**
     * 教学质量看板（教师端，单课程）
     */
    @SaCheckPermission("education:analytics:board")
    @GetMapping("/courseQuality")
    public R<Map<String, Object>> courseQuality(@RequestParam Long courseId) {
        return R.ok(analyticsService.courseQuality(courseId));
    }

    /**
     * 学生学业档案（教师端，跨课程聚合）
     */
    @SaCheckPermission("education:analytics:archive")
    @GetMapping("/archive/{userId}")
    public R<Map<String, Object>> studentArchive(
        @NotNull(message = "学生不能为空") @PathVariable Long userId) {
        return R.ok(analyticsService.studentArchive(userId));
    }

    /**
     * 我的课程掌握度与能力档案（学生端）
     */
    @SaCheckPermission("education:analytics:my")
    @GetMapping("/masteryProfile")
    public R<Map<String, Object>> masteryProfile() {
        return R.ok(analyticsService.masteryProfile());
    }

    /**
     * 学生个体详情
     */
    @SaCheckPermission("education:analytics:list")
    @GetMapping("/student/{userId}")
    public R<Map<String, Object>> studentDetail(@NotNull(message = "学生不能为空") @PathVariable Long userId,
                                                @RequestParam Long courseId) {
        return R.ok(analyticsService.studentDetail(courseId, userId));
    }

    /**
     * 我的成长档案（学生本人）
     */
    @SaCheckPermission("education:analytics:my")
    @GetMapping("/my")
    public R<Map<String, Object>> my() {
        return R.ok(analyticsService.myProfile());
    }
}
