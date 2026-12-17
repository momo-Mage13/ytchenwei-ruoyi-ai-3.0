package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.education.service.IEduRecommendationService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 个性化推荐（学生端）
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/recommendation")
public class EduRecommendationController {

    private final IEduRecommendationService recommendationService;

    /**
     * 我的推荐（薄弱知识点 → 练习题/实训关卡/作业 + 学习建议）
     */
    @SaCheckPermission("education:recommendation:my")
    @GetMapping("/my")
    public R<Map<String, Object>> my(@RequestParam(required = false) Long courseId) {
        return R.ok(recommendationService.myRecommendations(courseId));
    }
}
