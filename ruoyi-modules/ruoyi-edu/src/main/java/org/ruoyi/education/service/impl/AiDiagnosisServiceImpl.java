package org.ruoyi.education.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.deepseek.DeepSeekClient;
import org.ruoyi.common.core.exception.ServiceException;
import org.ruoyi.common.core.utils.MapstructUtils;
import org.ruoyi.common.satoken.utils.LoginHelper;
import org.ruoyi.core.page.PageQuery;
import org.ruoyi.core.page.TableDataInfo;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.bo.EduDiagnosisSubmitBo;
import org.ruoyi.education.domain.vo.EduCodeSubmissionVo;
import org.ruoyi.education.mapper.EduCodeSubmissionMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * AI代码诊断：DeepSeek结构化诊断 → 存入统一提交表（biz_type=1）→ 进学习档案
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AiDiagnosisServiceImpl extends ServiceImpl<EduCodeSubmissionMapper, EduCodeSubmission>
    implements org.ruoyi.education.service.IAiDiagnosisService {

    private final DeepSeekClient deepSeekClient;

    @Override
    public EduCodeSubmissionVo submit(EduDiagnosisSubmitBo bo) {
        Long userId = LoginHelper.getUserId();
        org.ruoyi.education.compile.JudgeLanguage language =
            org.ruoyi.education.compile.JudgeLanguage.of(bo.getLanguage());
        Map<String, Object> diagnosis = doDiagnose(bo.getCode(), language);

        EduCodeSubmission submission = new EduCodeSubmission();
        submission.setUserId(userId);
        submission.setCourseId(bo.getCourseId());
        submission.setBizType(Integer.valueOf(EduConstants.SUBMIT_DIAGNOSIS));
        submission.setBizId(0L);
        submission.setCode(bo.getCode());
        submission.setLanguage(language.getCode());
        BigDecimal score = toScore(diagnosis.get("score"));
        submission.setAiScore(score);
        submission.setAiComment(firstProblem(diagnosis));
        submission.setFinalScore(score);
        submission.setStatus(EduConstants.SUBMIT_STATUS_JUDGED);
        submission.setSubmitTime(new Date());
        submission.setJudgeJson(JSONUtil.toJsonStr(diagnosis));
        baseMapper.insert(submission);
        return MapstructUtils.convert(submission, EduCodeSubmissionVo.class);
    }

    @Override
    public TableDataInfo<EduCodeSubmissionVo> myRecords(PageQuery pageQuery) {
        LambdaQueryWrapper<EduCodeSubmission> lqw = Wrappers.lambdaQuery(EduCodeSubmission.class)
            .eq(EduCodeSubmission::getUserId, LoginHelper.getUserId())
            .eq(EduCodeSubmission::getBizType, Integer.valueOf(EduConstants.SUBMIT_DIAGNOSIS))
            .orderByDesc(EduCodeSubmission::getSubmitTime);
        Page<EduCodeSubmissionVo> page = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(page);
    }

    @Override
    public EduCodeSubmissionVo myDetail(Long id) {
        EduCodeSubmission submission = baseMapper.selectById(id);
        if (submission == null
            || !Integer.valueOf(EduConstants.SUBMIT_DIAGNOSIS).equals(submission.getBizType())
            || !LoginHelper.getUserId().equals(submission.getUserId())) {
            throw new ServiceException("诊断记录不存在或无权访问");
        }
        return MapstructUtils.convert(submission, EduCodeSubmissionVo.class);
    }

    private Map<String, Object> doDiagnose(String code, org.ruoyi.education.compile.JudgeLanguage language) {
        if (!deepSeekClient.isConfigured()) {
            throw new ServiceException("未配置DeepSeek API Key，无法进行AI诊断，请设置环境变量 DEEPSEEK_API_KEY");
        }
        String prompt = "请对以下" + language.getDisplayName() + "代码进行教学诊断，从语法错误、逻辑错误、运行时风险、代码规范四个方面分析，"
            + "结合该语言的语法特性与常见陷阱，识别薄弱知识点，并给出针对性学习建议。\n"
            + "返回JSON，格式：{\"errorType\":\"syntax|logic|runtime|style|none\","
            + "\"lineHints\":[{\"line\":行号数字,\"issue\":\"该行问题说明\"}],"
            + "\"problems\":[\"问题描述1\",\"问题描述2\"],"
            + "\"suggestions\":[\"改进与学习建议1\"],"
            + "\"knowledgePoints\":[\"涉及或薄弱的知识点，如：循环结构、数组\"],"
            + "\"score\":0到100的整数质量分}\n"
            + "学生代码：\n" + code;
        Map<String, Object> result = deepSeekClient.chatJson(
            "你是" + language.getDisplayName() + "程序设计课程的教学专家，诊断结论要具体到行号与代码位置，只输出JSON。",
            prompt, new TypeReference<LinkedHashMap<String, Object>>() {
            });
        if (result == null || result.isEmpty()) {
            throw new ServiceException("AI诊断未返回有效结果，请稍后重试");
        }
        return result;
    }

    private BigDecimal toScore(Object value) {
        if (value == null) {
            return null;
        }
        try {
            BigDecimal score = new BigDecimal(String.valueOf(value));
            if (score.compareTo(BigDecimal.ZERO) < 0) {
                return BigDecimal.ZERO;
            }
            if (score.compareTo(BigDecimal.valueOf(100)) > 0) {
                return BigDecimal.valueOf(100);
            }
            return score.setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String firstProblem(Map<String, Object> diagnosis) {
        Object problems = diagnosis.get("problems");
        if (problems instanceof java.util.List<?> list && !list.isEmpty()) {
            return String.valueOf(list.get(0));
        }
        return "AI诊断完成，详见结构化结果。";
    }
}
