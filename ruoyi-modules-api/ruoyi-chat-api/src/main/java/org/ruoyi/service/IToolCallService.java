package org.ruoyi.service;

import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.entity.chat.tool.Tools;
import org.ruoyi.domain.vo.ToolCallRequest;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 工具调用（Function Calling）服务
 */
public interface IToolCallService {

    /**
     * 带工具调用的对话。模型可决定是否调用工具，服务端自动执行并将结果回传。
     *
     * @param model         模型名称
     * @param userMessage   用户消息
     * @param tools         可用工具列表
     * @param toolFunctions 工具名 -> 执行函数的映射
     * @return 最终回答文本
     */
    String chatWithTools(String model, String userMessage,
                         List<Tools> tools,
                         Map<String, Function<String, String>> toolFunctions);

    /**
     * 带工具调用的对话（带系统提示词）
     *
     * @param model         模型名称
     * @param systemPrompt  系统提示词
     * @param userMessage   用户消息
     * @param tools         可用工具列表
     * @param toolFunctions 工具名 -> 执行函数的映射
     * @return 最终回答文本
     */
    String chatWithTools(String model, String systemPrompt, String userMessage,
                         List<Tools> tools,
                         Map<String, Function<String, String>> toolFunctions);

    /**
     * 解析模型返回中的工具调用请求
     *
     * @param response 模型原始返回
     * @return 工具调用列表（id, name, arguments），如果没有工具调用则返回空列表
     */
    List<ToolCallRequest> parseToolCalls(String response);
}
