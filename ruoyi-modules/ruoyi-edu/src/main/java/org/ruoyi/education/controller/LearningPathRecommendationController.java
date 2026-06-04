package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.web.core.BaseController;
import org.ruoyi.education.service.ILearningPathRecommendationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学习路径推荐Controller
 * 提供数据分析和个性化推荐功能
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/recommendation")
public class LearningPathRecommendationController extends BaseController {

    private final ILearningPathRecommendationService recommendationService;

    /**
     * 生成个性化学习路径
     *
     * @param params 参数(studentId, courseId)
     */
    @SaCheckPermission("education:recommendation:path")
    @PostMapping("/generatePath")
    public R<String> generatePath(@RequestBody Map<String, Long> params) {
        Long studentId = params.get("studentId");
        Long courseId = params.get("courseId");

        if (studentId == null || courseId == null) {
            return R.fail("学生ID和课程ID不能为空");
        }

        String path = recommendationService.generatePersonalizedPath(studentId, courseId);
        return R.ok(null, path);
    }

    /**
     * 分析学生学习模式
     *
     * @param studentId 学生ID
     */
    @SaCheckPermission("education:recommendation:pattern")
    @GetMapping("/learningPattern/{studentId}")
    public R<Map<String, Object>> getLearningPattern(@NotNull(message = "学生ID不能为空") @PathVariable Long studentId) {
        Map<String, Object> pattern = recommendationService.analyzeLearningPattern(studentId);
        return R.ok(pattern);
    }

    /**
     * 获取课程推荐(协同过滤)
     *
     * @param studentId 学生ID
     */
    @SaCheckPermission("education:recommendation:courses")
    @GetMapping("/recommendedCourses/{studentId}")
    public R<List<Map<String, Object>>> getRecommendedCourses(@NotNull(message = "学生ID不能为空") @PathVariable Long studentId) {
        List<Map<String, Object>> courses = recommendationService.recommendCoursesByCollaborativeFiltering(studentId);
        return R.ok(courses);
    }

    /**
     * 知识点掌握度分析
     *
     * @param studentId 学生ID
     * @param courseId  课程ID
     */
    @SaCheckPermission("education:recommendation:mastery")
    @GetMapping("/knowledgeMastery")
    public R<Map<String, Object>> getKnowledgeMastery(@RequestParam Long studentId,
                                                       @RequestParam Long courseId) {
        Map<String, Object> mastery = recommendationService.analyzeKnowledgeMastery(studentId, courseId);
        return R.ok(mastery);
    }

    /**
     * 学习效果预测
     *
     * @param studentId 学生ID
     * @param courseId  课程ID
     */
    @SaCheckPermission("education:recommendation:predict")
    @GetMapping("/predictOutcome")
    public R<Map<String, Object>> predictOutcome(@RequestParam Long studentId,
                                                  @RequestParam Long courseId) {
        Map<String, Object> prediction = recommendationService.predictLearningOutcome(studentId, courseId);
        return R.ok(prediction);
    }

    /**
     * 获取学习数据仪表盘
     *
     * @param studentId 学生ID
     */
    @SaCheckPermission("education:recommendation:dashboard")
    @GetMapping("/dashboard/{studentId}")
    public R<Map<String, Object>> getDashboard(@NotNull(message = "学生ID不能为空") @PathVariable Long studentId) {
        Map<String, Object> dashboard = new java.util.HashMap<>();

        // 综合数据
        dashboard.put("learningPattern", recommendationService.analyzeLearningPattern(studentId));
        dashboard.put("recommendedCourses", recommendationService.recommendCoursesByCollaborativeFiltering(studentId));

        return R.ok(dashboard);
    }
}
