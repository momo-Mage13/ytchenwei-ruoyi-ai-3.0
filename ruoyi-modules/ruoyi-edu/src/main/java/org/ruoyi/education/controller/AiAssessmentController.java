package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.log.annotation.Log;
import org.ruoyi.common.log.enums.BusinessType;
import org.ruoyi.common.web.core.BaseController;
import org.ruoyi.education.domain.vo.AiAssessmentReportVo;
import org.ruoyi.education.service.IAiAssessmentService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * AI评估报告Controller
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/assessment")
public class AiAssessmentController extends BaseController {

    private final IAiAssessmentService assessmentService;

    /**
     * 生成学生综合评估报告
     *
     * @param params 参数(studentId, courseId)
     */
    @SaCheckPermission("education:assessment:generate")
    @Log(title = "AI评估报告", businessType = BusinessType.OTHER)
    @PostMapping("/generate")
    public R<AiAssessmentReportVo> generateReport(@RequestBody Map<String, Long> params) {
        Long studentId = params.get("studentId");
        Long courseId = params.get("courseId");

        if (studentId == null) {
            return R.fail("学生ID不能为空");
        }

        AiAssessmentReportVo report = assessmentService.generateAssessmentReport(studentId, courseId);
        return R.ok(report);
    }

    /**
     * 分析学生学习能力
     *
     * @param studentId 学生ID
     */
    @SaCheckPermission("education:assessment:analyze")
    @GetMapping("/analyzeAbility/{studentId}")
    public R<String> analyzeAbility(@NotNull(message = "学生ID不能为空") @PathVariable Long studentId) {
        String analysis = assessmentService.analyzeLearningAbility(studentId);
        return R.ok(null, analysis);
    }

    /**
     * 批改作业
     *
     * @param homeworkId 作业ID
     * @param params     参数(content)
     */
    @SaCheckPermission("education:assessment:grade")
    @Log(title = "AI作业批改", businessType = BusinessType.OTHER)
    @PostMapping("/gradeHomework/{homeworkId}")
    public R<String> gradeHomework(@NotNull(message = "作业ID不能为空") @PathVariable Long homeworkId,
                                    @RequestBody Map<String, String> params) {
        String content = params.get("content");
        if (content == null || content.isEmpty()) {
            return R.fail("作业内容不能为空");
        }

        String feedback = assessmentService.gradeHomework(homeworkId, content);
        return R.ok(null, feedback);
    }

    /**
     * 获取学习建议
     *
     * @param studentId 学生ID
     */
    @SaCheckPermission("education:assessment:suggestions")
    @GetMapping("/suggestions/{studentId}")
    public R<String> getLearningSuggestions(@NotNull(message = "学生ID不能为空") @PathVariable Long studentId) {
        String suggestions = assessmentService.generateLearningSuggestions(studentId);
        return R.ok(null, suggestions);
    }

    /**
     * 获取学生综合能力雷达图数据
     *
     * @param studentId 学生ID
     */
    @SaCheckPermission("education:assessment:radar")
    @GetMapping("/radar/{studentId}")
    public R<Map<String, Object>> getRadarData(@NotNull(message = "学生ID不能为空") @PathVariable Long studentId) {
        Map<String, Object> radarData = new HashMap<>();
        
        // 维度数据
        radarData.put("dimensions", new String[]{"理论知识", "实践能力", "创新思维", "学习态度", "合作交流"});
        
        // 评分数据(示例)
        radarData.put("scores", new Integer[]{85, 70, 75, 90, 80});
        
        // 满分
        radarData.put("fullScore", 100);
        
        return R.ok(radarData);
    }
}
