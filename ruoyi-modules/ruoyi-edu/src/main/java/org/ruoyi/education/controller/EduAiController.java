package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.vo.EduAiSuggestionVo;
import org.ruoyi.education.service.IEduAiService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI 学术辅助（F1 启发式研讨 / F2 问题归因讲解 / F3 个性化建议）
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/ai")
public class EduAiController {

    private final IEduAiService aiService;

    /**
     * F1 启发式研讨对话
     */
    @SaCheckPermission("education:ai:socratic")
    @PostMapping("/socratic")
    public R<Map<String, Object>> socratic(@RequestBody Map<String, Object> body) {
        String message = (String) body.get("message");
        Long courseId = body.get("courseId") == null ? null : Long.valueOf(String.valueOf(body.get("courseId")));
        @SuppressWarnings("unchecked")
        List<Map<String, String>> history = (List<Map<String, String>>) body.get("history");
        String answer = aiService.socratic(message, history, courseId);
        return R.ok(Map.of("answer", answer));
    }

    /**
     * F2 问题归因与讲解
     */
    @SaCheckPermission("education:ai:explain")
    @PostMapping("/explain")
    public R<Map<String, Object>> explain(@RequestBody Map<String, Object> body) {
        Long reviewItemId = body.get("reviewItemId") == null ? null : Long.valueOf(String.valueOf(body.get("reviewItemId")));
        return R.ok(aiService.explain(reviewItemId,
            (String) body.get("question"), (String) body.get("myAnswer"), (String) body.get("correctAnswer")));
    }

    /**
     * F3 个性化学习与教学建议
     */
    @SaCheckPermission("education:ai:suggest")
    @GetMapping("/suggest")
    public R<Map<String, Object>> suggest(@RequestParam(required = false) Long courseId) {
        return R.ok(aiService.suggest(courseId));
    }

    /**
     * 我的 AI 记录
     */
    @SaCheckPermission("education:ai:suggest")
    @GetMapping("/records")
    public TableDataInfo<EduAiSuggestionVo> records(@RequestParam(required = false) String type, PageQuery pageQuery) {
        return aiService.myRecords(type, pageQuery);
    }
}
