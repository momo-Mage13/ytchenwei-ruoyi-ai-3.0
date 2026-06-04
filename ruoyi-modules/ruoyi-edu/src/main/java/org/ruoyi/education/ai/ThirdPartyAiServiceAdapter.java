package org.ruoyi.education.ai;

import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.entity.chat.ChatCompletion;
import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.openai.OpenAiStreamClient;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 第三方AI服务适配器
 * 支持多种AI服务提供商
 *
 * @author ruoyi
 * @date 2025-05-07
 */
@Slf4j
@Service
public class ThirdPartyAiServiceAdapter {

    /**
     * 调用OpenAI兼容的API
     *
     * @param apiKey    API密钥
     * @param apiHost   API地址
     * @param modelName 模型名称
     * @param prompt    提示词
     * @return AI响应
     */
    public String callOpenAiCompatibleApi(String apiKey, String apiHost, String modelName, String prompt) {
        log.info("调用OpenAI兼容API: model={}, host={}", modelName, apiHost);

        try {
            OpenAiStreamClient client = new OpenAiStreamClient.Builder()
                    .apiKey(Collections.singletonList(apiKey))
                    .apiHost(apiHost)
                    .build();

            List<Message> messages = Collections.singletonList(
                    Message.builder().role(Message.Role.USER).content(prompt).build()
            );

            ChatCompletion completion = ChatCompletion.builder()
                    .messages(messages)
                    .model(modelName)
                    .stream(false)
                    .build();

            // 同步调用
            var response = client.chatCompletion(completion);
            
            if (response != null && response.getChoices() != null && !response.getChoices().isEmpty()) {
                Object content = response.getChoices().get(0).getMessage().getContent();
                return content != null ? content.toString() : "";
            }

            return "";
        } catch (Exception e) {
            log.error("调用OpenAI兼容API失败", e);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage());
        }
    }

    /**
     * 生成学习路径推荐
     *
     * @param studentProfile 学生画像数据
     * @param courseContent  课程内容
     * @return 推荐的学习路径JSON
     */
    public String generateLearningPathRecommendation(Map<String, Object> studentProfile, String courseContent) {
        String prompt = String.format("""
                基于以下学生信息和课程内容，生成个性化的学习路径推荐：
                
                学生信息：
                %s
                
                课程内容：
                %s
                
                请返回JSON格式的学习路径，包含：
                1. 学习步骤列表（每个步骤包含标题、描述、预计时间、资源）
                2. 总步骤数
                3. 预计总时间
                4. 难度级别
                
                只返回JSON，不要其他说明文字。
                """, studentProfile.toString(), courseContent);

        // TODO: 根据配置选择实际的AI服务提供商
        return callOpenAiCompatibleApi(
                "your-api-key",
                "https://api.openai.com/v1/",
                "gpt-3.5-turbo",
                prompt
        );
    }

    /**
     * 分析学生学习行为
     *
     * @param behaviorData 行为数据
     * @return 分析结果JSON
     */
    public String analyzeStudentBehavior(Map<String, Object> behaviorData) {
        String prompt = String.format("""
                分析以下学生学习行为数据，给出评估和建议：
                
                行为数据：
                %s
                
                请分析：
                1. 学习习惯评价
                2. 优势分析
                3. 问题识别
                4. 改进建议
                
                返回JSON格式的分析结果。
                """, behaviorData.toString());

        return callOpenAiCompatibleApi(
                "your-api-key",
                "https://api.openai.com/v1/",
                "gpt-3.5-turbo",
                prompt
        );
    }

    /**
     * 智能作业批改
     *
     * @param question      题目
     * @param studentAnswer 学生答案
     * @param standardAnswer 标准答案
     * @return 批改结果
     */
    public String gradeHomeworkIntelligent(String question, String studentAnswer, String standardAnswer) {
        String prompt = String.format("""
                请对以下作业进行智能批改：
                
                题目：%s
                
                学生答案：
                %s
                
                标准答案：
                %s
                
                请给出：
                1. 评分（0-100）
                2. 等级（优秀/良好/中等/及格/不及格）
                3. 详细评语
                4. 改进建议
                
                返回JSON格式。
                """, question, studentAnswer, standardAnswer);

        return callOpenAiCompatibleApi(
                "your-api-key",
                "https://api.openai.com/v1/",
                "gpt-3.5-turbo",
                prompt
        );
    }
}
