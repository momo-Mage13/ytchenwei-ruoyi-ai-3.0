package org.ruoyi.education.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.chat.deepseek.DeepSeekClient;
import org.ruoyi.common.core.domain.R;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.education.service.IEduAnalyticsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 评语辅助生成（教师端）
 * <p>基于学生学业档案聚合数据生成评语，AI 不可用时降级为模板</p>
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/education/comment")
public class EduCommentController {

    private final IEduAnalyticsService analyticsService;
    private final DeepSeekClient deepSeekClient;

    /**
     * 生成学生评语
     */
    @SaCheckPermission("education:comment:generate")
    @PostMapping("/generate")
    public R<Map<String, Object>> generate(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(String.valueOf(body.get("userId")));
        Map<String, Object> archive = analyticsService.studentArchive(userId);

        String name = String.valueOf(((Map<?, ?>) archive.get("basic")).get("name"));
        int courseCount = ((Number) archive.get("courseCount")).intValue();
        long reviewPending = ((Number) archive.get("reviewPending")).longValue();
        long reviewMastered = ((Number) archive.get("reviewMastered")).longValue();
        long todoPending = ((Number) archive.get("todoPending")).longValue();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> courses = (List<Map<String, Object>>) archive.get("courses");
        StringBuilder courseLines = new StringBuilder();
        for (Map<String, Object> course : courses) {
            Object avg = course.get("avgScore");
            courseLines.append(course.get("courseName"))
                .append("（提交").append(course.get("submissionCount")).append("次，平均分")
                .append(avg == null ? "暂无" : avg).append("）；");
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> weak = (List<Map<String, Object>>) archive.get("weakPoints");
        StringBuilder weakLines = new StringBuilder();
        for (Map<String, Object> wp : weak) {
            weakLines.append(wp.get("name")).append("（掌握度").append(wp.get("mastery")).append("）；");
        }

        String fact = "姓名" + name + "；在修" + courseCount + "门课；" + courseLines
            + "待补强" + reviewPending + "条、已掌握" + reviewMastered + "条；待完成待办" + todoPending + "项；"
            + "薄弱知识点：" + (weakLines.length() == 0 ? "无" : weakLines);

        String comment;
        if (deepSeekClient.isConfigured()) {
            try {
                comment = deepSeekClient.chat(
                    "你是高校教师，为学生的阶段性学习写评语。要求：120字以内，先肯定优点，再指出1-2个具体问题，最后给出可执行建议；语气专业平和，不要出现分数罗列。",
                    "学生学业数据：" + fact);
            } catch (Exception e) {
                comment = templateComment(name, reviewPending, todoPending);
            }
        } else {
            comment = templateComment(name, reviewPending, todoPending);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("comment", StringUtils.isBlank(comment) ? templateComment(name, reviewPending, todoPending) : comment);
        result.put("aiGenerated", deepSeekClient.isConfigured());
        return R.ok(result);
    }

    /**
     * AI 不可用时的模板评语
     */
    private String templateComment(String name, long reviewPending, long todoPending) {
        String head = name + "同学本阶段学习态度端正，能够按时参与课程活动。";
        String middle = reviewPending > 0
            ? "目前仍有" + reviewPending + "个知识点待补强，建议针对薄弱环节增加练习频次。"
            : "知识点掌握情况良好，可以尝试更有挑战性的任务。";
        String tail = todoPending > 0
            ? "另有" + todoPending + "项待办尚未完成，请注意截止时间，合理安排学习节奏。"
            : "学习节奏稳定，望继续保持。";
        return head + middle + tail;
    }
}
