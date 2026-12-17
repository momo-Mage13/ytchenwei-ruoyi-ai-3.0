package org.ruoyi.education.compile;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.deepseek.DeepSeekClient;
import org.ruoyi.common.core.utils.StringUtils;
import org.ruoyi.education.constant.EduConstants;
import org.ruoyi.education.domain.EduCodeSubmission;
import org.ruoyi.education.domain.EduJudgeCase;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统一判分管线（作业/练习编程题/实训关卡共用）：
 * 编译 → 逐用例运行 → 客观分（加权通过率） → AI质量分（DeepSeek结构化） → 综合分（权重可配）。
 * <p>支持C/C++/Java/Python；工具链缺失时该语言自动降级为纯AI评分；AI不可用时仅客观分。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JudgeService {

    private final CompileService compileService;
    private final CompileProperties props;
    private final DeepSeekClient deepSeekClient;

    /**
     * 执行判分，结果写入submission（不负责落库）。
     *
     * @param submission  提交记录（须已设置code与language）
     * @param cases       测试用例（可为空，表示无客观判分）
     * @param title       题目/关卡名称（AI评分上下文）
     * @param requirement 任务描述（可为null）
     */
    public void judge(EduCodeSubmission submission, List<EduJudgeCase> cases, String title, String requirement) {
        JudgeLanguage language = JudgeLanguage.of(submission.getLanguage());
        boolean compileAvailable = compileService.available(language);
        BigDecimal objective = null;
        String compileLog = null;
        List<Map<String, Object>> caseResults = new ArrayList<>();

        if (compileAvailable) {
            CompileService.CompileResult result = compileService.compile(language, submission.getCode());
            compileLog = result.compileLog();
            if (result.success()) {
                try {
                    objective = runAllCases(result.runCommand(), cases, caseResults);
                } finally {
                    compileService.cleanup(result.workDir());
                }
            } else {
                objective = BigDecimal.ZERO;
            }
        } else {
            compileLog = compileService.unavailableMessage(language);
        }
        submission.setCompileLog(compileLog);
        submission.setObjectiveScore(objective);

        BigDecimal aiScore = null;
        String aiComment = null;
        if (deepSeekClient.isConfigured()) {
            try {
                Map<String, Object> ai = aiScore(language, submission.getCode(), compileLog,
                    compileAvailable, objective, caseResults, title, requirement);
                if (ai != null) {
                    aiScore = toScore(ai.get("score"));
                    Object comment = ai.get("comment");
                    aiComment = comment == null ? null : String.valueOf(comment);
                }
            } catch (Exception e) {
                log.warn("AI评分失败（不阻断客观判分）: {}", e.getMessage());
            }
        }
        submission.setAiScore(aiScore);
        submission.setAiComment(aiComment);
        submission.setFinalScore(computeFinal(objective, aiScore));
        submission.setStatus(EduConstants.SUBMIT_STATUS_JUDGED);

        Map<String, Object> judgeJson = new LinkedHashMap<>();
        judgeJson.put("language", language.getCode());
        judgeJson.put("compileAvailable", compileAvailable);
        judgeJson.put("aiAvailable", deepSeekClient.isConfigured());
        judgeJson.put("caseCount", cases == null ? 0 : cases.size());
        judgeJson.put("cases", caseResults);
        submission.setJudgeJson(JSONUtil.toJsonStr(judgeJson));
    }

    /**
     * 工作台自定义输入运行（不计分）：编译一次并运行指定输入。
     */
    public Map<String, Object> runWithInput(String languageCode, String code, String stdinText) {
        JudgeLanguage language = JudgeLanguage.of(languageCode);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("language", language.getCode());
        if (!compileService.available(language)) {
            result.put("compileSuccess", false);
            result.put("compileLog", "编译环境未配置：未找到" + language.getDisplayName()
                + "所需工具链，请使用「提交判分」进行AI评分。");
            return result;
        }
        CompileService.CompileResult compiled = compileService.compile(language, code);
        result.put("compileLog", compiled.compileLog());
        if (!compiled.success()) {
            result.put("compileSuccess", false);
            return result;
        }
        try {
            CompileService.RunResult run = compileService.run(compiled.runCommand(), stdinText);
            result.put("compileSuccess", true);
            result.put("timedOut", run.timedOut());
            result.put("exitCode", run.exitCode());
            result.put("stdout", run.stdout());
            result.put("stderr", run.stderr());
            return result;
        } finally {
            compileService.cleanup(compiled.workDir());
        }
    }

    /**
     * 逐用例运行并计算加权通过率（×100保留两位小数）。
     * 判分结果不含expected_output，学生端可见。
     */
    private BigDecimal runAllCases(List<String> runCommand, List<EduJudgeCase> cases,
                                   List<Map<String, Object>> caseResults) {
        if (cases == null || cases.isEmpty()) {
            return null;
        }
        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal passedWeight = BigDecimal.ZERO;
        for (EduJudgeCase judgeCase : cases) {
            BigDecimal weight = judgeCase.getScoreWeight() == null ? BigDecimal.ONE : judgeCase.getScoreWeight();
            totalWeight = totalWeight.add(weight);
            CompileService.RunResult run = compileService.run(runCommand, judgeCase.getInputText());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", judgeCase.getName());
            boolean passed = run.completed() && !run.timedOut()
                && run.error() == null
                && StringUtils.trim(run.stdout()).equals(StringUtils.trim(normalize(judgeCase.getExpectedOutput())));
            if (passed) {
                passedWeight = passedWeight.add(weight);
            }
            item.put("passed", passed);
            item.put("timedOut", run.timedOut());
            item.put("stdoutExcerpt", excerpt(run.stdout()));
            caseResults.add(item);
        }
        if (totalWeight.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return passedWeight.multiply(BigDecimal.valueOf(100))
            .divide(totalWeight, 2, RoundingMode.HALF_UP);
    }

    private Map<String, Object> aiScore(JudgeLanguage language, String code, String compileLog, boolean compileAvailable,
                                        BigDecimal objective, List<Map<String, Object>> caseResults,
                                        String title, String requirement) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是").append(language.getDisplayName())
            .append("程序设计课程的助教，请对学生提交的代码进行质量评分。\n");
        prompt.append("题目：").append(StringUtils.defaultString(title)).append('\n');
        if (StringUtils.isNotBlank(requirement)) {
            prompt.append("题目要求：").append(StringUtils.substring(stripHtml(requirement), 0, 500)).append('\n');
        }
        prompt.append("编译信息：").append(compileAvailable
            ? StringUtils.defaultString(compileLog, "编译通过")
            : "编译环境未配置，无法验证编译").append('\n');
        if (objective != null) {
            prompt.append("客观得分（用例通过率）：").append(objective).append('\n');
            long passed = caseResults.stream().filter(c -> Boolean.TRUE.equals(c.get("passed"))).count();
            prompt.append("用例通过情况：").append(passed).append('/').append(caseResults.size()).append('\n');
        }
        prompt.append("学生代码（").append(language.getDisplayName()).append("）：\n").append(code).append("\n\n");
        prompt.append("请结合该语言的语法特性与惯用写法，从代码规范性、逻辑正确性、结构设计、知识点运用四个维度综合评分，");
        prompt.append("返回JSON：{\"score\":0到100的整数,\"comment\":\"总评语，指出优点与改进建议，150字以内\"}。");
        return deepSeekClient.chatJson("你是严谨的编程课程助教，只输出JSON。",
            prompt.toString(), new TypeReference<>() {
            });
    }

    private BigDecimal computeFinal(BigDecimal objective, BigDecimal aiScore) {
        boolean hasObjective = objective != null;
        boolean hasAi = aiScore != null;
        if (!hasObjective && !hasAi) {
            return null;
        }
        if (hasObjective && hasAi) {
            BigDecimal objWeight = BigDecimal.valueOf(props.getObjectiveWeight());
            BigDecimal aiWeight = BigDecimal.valueOf(props.getAiWeight());
            BigDecimal total = objWeight.add(aiWeight).max(BigDecimal.valueOf(1));
            return objective.multiply(objWeight).add(aiScore.multiply(aiWeight))
                .divide(total, 2, RoundingMode.HALF_UP);
        }
        return (hasObjective ? objective : aiScore).setScale(2, RoundingMode.HALF_UP);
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

    private String normalize(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\r\n", "\n").replace('\r', '\n');
    }

    private String excerpt(String text) {
        String value = StringUtils.defaultString(text);
        return value.length() > 200 ? value.substring(0, 200) + "..." : value;
    }

    private String stripHtml(String html) {
        return html.replaceAll("<[^>]+>", "").replaceAll("\\s+", " ").trim();
    }
}
