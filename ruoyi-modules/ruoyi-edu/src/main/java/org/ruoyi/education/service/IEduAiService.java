package org.ruoyi.education.service;

import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.domain.vo.EduAiSuggestionVo;

import java.util.List;
import java.util.Map;

/**
 * AI 学术辅助 Service 接口（F1 启发式研讨 / F2 问题归因讲解 / F3 个性化建议）
 */
public interface IEduAiService {

    /** F1 启发式研讨对话：返回引导式追问而非直接答案 */
    String socratic(String message, List<Map<String, String>> history, Long courseId);

    /** F2 问题归因与讲解：基于错题复盘项或自由提问 */
    Map<String, Object> explain(Long reviewItemId, String question, String myAnswer, String correctAnswer);

    /** F3 个性化学习与教学建议（学生基于掌握度档案，教师基于课程质量） */
    Map<String, Object> suggest(Long courseId);

    /** 我的 AI 记录 */
    TableDataInfo<EduAiSuggestionVo> myRecords(String type, PageQuery pageQuery);
}
