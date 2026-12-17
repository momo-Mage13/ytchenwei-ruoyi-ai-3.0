package org.ruoyi.education.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.ruoyi.common.chat.deepseek.DeepSeekClient;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.EduAiSuggestion;
import org.ruoyi.education.domain.EduReviewItem;
import org.ruoyi.education.domain.vo.EduAiSuggestionVo;
import org.ruoyi.education.mapper.EduAiSuggestionMapper;
import org.ruoyi.education.mapper.EduReviewItemMapper;
import org.ruoyi.education.service.IEduAiService;
import org.ruoyi.education.service.IEduAnalyticsService;
import org.ruoyi.education.service.IEduEnrollmentService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 学术辅助 Service 业务层处理（F1/F2/F3）
 */
@RequiredArgsConstructor
@Service
public class EduAiServiceImpl implements IEduAiService {

    private final DeepSeekClient deepSeekClient;
    private final EduAiSuggestionMapper suggestionMapper;
    private final EduReviewItemMapper reviewItemMapper;
    private final IEduAnalyticsService analyticsService;
    private final IEduEnrollmentService enrollmentService;

    @Override
    public String socratic(String message, List<Map<String, String>> history, Long courseId) {
        requireConfigured();
        StringBuilder dialog = new StringBuilder();
        if (history != null) {
            for (Map<String, String> turn : history) {
                String who = "assistant".equals(turn.get("role")) ? "助教" : "学生";
                dialog.append(who).append("：").append(turn.get("content")).append("\n");
            }
        }
        String system = "你是一名采用苏格拉底式启发法的大学课程助教。学生提出问题时，"
            + "你不要直接给出完整答案，而是先肯定其思考中合理的部分，再用 2-3 个由浅入深的追问引导学生自己发现关键点，"
            + "最后用一句话点明可以查阅的教材章节或知识点方向。语气平等、简洁，面向大学生，不使用儿童化表达。";
        String prompt = (courseId == null ? "" : "当前课程ID为" + courseId + "，")
            + "以下是此前的对话：\n" + dialog + "学生最新问题：" + message;
        String answer = deepSeekClient.chat(system, prompt, 0.7);
        save("socratic", null, message, answer);
        return answer;
    }

    @Override
    public Map<String, Object> explain(Long reviewItemId, String question, String myAnswer, String correctAnswer) {
        requireConfigured();
        String q = question;
        String mine = myAnswer;
        String correct = correctAnswer;
        if (reviewItemId != null) {
            EduReviewItem item = reviewItemMapper.selectById(reviewItemId);
            if (item == null) {
                throw new ServiceException("复盘项不存在");
            }
            q = item.getAnalysis() != null ? item.getAnalysis() : "题目作答错误";
            mine = item.getWrongAnswer();
            correct = item.getCorrectAnswer();
        }
        if (q == null || q.isBlank()) {
            throw new ServiceException("请描述问题或选择复盘项");
        }
        String prompt = "学生问题：" + q
            + "\n学生作答：" + (mine == null ? "（未提供）" : mine)
            + "\n参考答案：" + (correct == null ? "（未提供）" : correct)
            + "\n请返回JSON：{\"rootCause\":\"错误根因（一句话，指向具体概念或步骤）\","
            + "\"misconception\":\"背后可能的错误认知\","
            + "\"explanation\":\"分层讲解，3-5句话，从概念到步骤\","
            + "\"steps\":[\"修复或改进步骤1\",\"步骤2\"],"
            + "\"knowledgePoints\":[\"需要补的知识点\"],"
            + "\"exercise\":\"一道同类型变式练习的题目描述\"}";
        Map<String, Object> result = deepSeekClient.chatJson(
            "你是大学程序设计课程的学业辅导教师，擅长从学生错误中定位概念性根因，面向大学生，只输出JSON。",
            prompt, new TypeReference<LinkedHashMap<String, Object>>() {
            });
        if (result == null || result.isEmpty()) {
            throw new ServiceException("AI未返回有效结果，请稍后重试");
        }
        save("explain", reviewItemId, q, String.valueOf(result.get("explanation")));
        result.put("reviewItemId", reviewItemId);
        return result;
    }

    @Override
    public Map<String, Object> suggest(Long courseId) {
        requireConfigured();
        boolean isTeacher = enrollmentService.myCourseIds().isEmpty();
        String profile;
        if (isTeacher) {
            Map<String, Object> quality = courseId == null ? null : analyticsService.courseQuality(courseId);
            profile = quality == null ? "暂无课程数据" : quality.toString();
        } else {
            Map<String, Object> mastery = analyticsService.masteryProfile();
            profile = mastery == null ? "暂无学习数据" : mastery.toString();
        }
        String prompt = (isTeacher
                ? "以下是某门课程的教学质量数据（出勤、作业完成、测验正确率、薄弱知识点分布等）：\n"
                : "以下是该学生的掌握度档案（各知识点正确率、薄弱环节、近期活动）：\n")
            + profile
            + "\n请返回JSON：{\"summary\":\"一句话总体判断\","
            + "\"suggestions\":[\"3-5条具体可执行的建议，每条不超过40字，指明动作与预期效果\"],"
            + "\"focus\":\"最需要优先处理的一件事\"}";
        Map<String, Object> result = deepSeekClient.chatJson(
            isTeacher
                ? "你是一名教学发展顾问，为大学教师提供基于数据的教学改进建议，务实、可执行，只输出JSON。"
                : "你是一名大学学业导师，为学生提供基于数据的个性化学习建议，务实、可执行，只输出JSON。",
            prompt, new TypeReference<LinkedHashMap<String, Object>>() {
            });
        if (result == null || result.isEmpty()) {
            throw new ServiceException("AI未返回有效结果，请稍后重试");
        }
        save("suggest", null, isTeacher ? "教学建议" : "学习建议", String.valueOf(result.get("summary")));
        return result;
    }

    @Override
    public TableDataInfo<EduAiSuggestionVo> myRecords(String type, PageQuery pageQuery) {
        Page<EduAiSuggestionVo> page = suggestionMapper.selectVoPage(pageQuery.build(),
            Wrappers.lambdaQuery(EduAiSuggestion.class)
                .eq(EduAiSuggestion::getUserId, LoginHelper.getUserId())
                .eq(type != null && !type.isBlank(), EduAiSuggestion::getType, type)
                .orderByDesc(EduAiSuggestion::getId));
        return TableDataInfo.build(page);
    }

    // ================= 私有 =================

    private void requireConfigured() {
        if (!deepSeekClient.isConfigured()) {
            throw new ServiceException("未配置 DeepSeek API Key，无法使用 AI 辅助，请设置环境变量 DEEPSEEK_API_KEY");
        }
    }

    private void save(String type, Long bizId, String question, String answer) {
        EduAiSuggestion s = new EduAiSuggestion();
        s.setUserId(LoginHelper.getUserId());
        s.setRole(enrollmentService.myCourseIds().isEmpty() ? "teacher" : "student");
        s.setCourseId(null);
        s.setType(type);
        s.setBizId(bizId);
        s.setQuestion(question);
        s.setAnswer(answer);
        s.setCreateTime(new Date());
        suggestionMapper.insert(s);
    }
}
