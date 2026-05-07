package org.ruoyi.chat.service.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.common.chat.entity.chat.Message;
import org.ruoyi.common.chat.entity.chat.tool.ToolCallFunction;
import org.ruoyi.common.chat.entity.chat.tool.ToolCalls;
import org.ruoyi.common.chat.entity.chat.tool.Tools;
import org.ruoyi.common.chat.request.ChatRequest;
import org.ruoyi.domain.vo.ToolCallRequest;
import org.ruoyi.service.ILlmGatewayService;
import org.ruoyi.service.IToolCallService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/**
 * 工具调用（Function Calling）服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ToolCallServiceImpl implements IToolCallService {

    private final ILlmGatewayService llmGatewayService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String chatWithTools(String model, String userMessage,
                                List<Tools> tools,
                                Map<String, Function<String, String>> toolFunctions) {
        return chatWithTools(model, null, userMessage, tools, toolFunctions);
    }

    @Override
    public String chatWithTools(String model, String systemPrompt, String userMessage,
                                List<Tools> tools,
                                Map<String, Function<String, String>> toolFunctions) {
        // 1. 构建首次请求（带工具定义）
        List<Message> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            messages.add(Message.builder().role(Message.Role.SYSTEM).content(systemPrompt).build());
        }
        messages.add(Message.builder().role(Message.Role.USER).content(userMessage).build());

        ChatRequest req = new ChatRequest();
        req.setModel(model);
        req.setMessages(messages);
        req.setTools(tools);
        req.setToolChoice("auto");
        req.setStream(false);

        // 2. 首次调用
        String firstResponse = llmGatewayService.invoke(req, 60000L);
        log.debug("工具调用首轮响应: {}", firstResponse);

        // 3. 判断是否为工具调用
        List<ToolCallRequest> toolCalls = parseToolCalls(firstResponse);
        if (toolCalls.isEmpty()) {
            return firstResponse;
        }

        // 4. 并行执行所有工具调用
        Map<String, String> toolResults = executeToolCalls(toolCalls, toolFunctions);

        // 5. 将工具结果回传，请求模型生成最终回答
        List<Message> followUpMessages = new ArrayList<>(messages);

        // 模型上一轮的工具调用消息
        List<ToolCalls> assistantToolCalls = new ArrayList<>();
        for (ToolCallRequest tcr : toolCalls) {
            assistantToolCalls.add(ToolCalls.builder()
                    .id(tcr.getId())
                    .type("function")
                    .function(ToolCallFunction.builder()
                            .name(tcr.getFunctionName())
                            .arguments(tcr.getArguments())
                            .build())
                    .build());
        }
        followUpMessages.add(Message.builder()
                .role(Message.Role.ASSISTANT)
                .toolCalls(assistantToolCalls)
                .build());

        // 每个工具执行结果作为 TOOL 消息
        for (ToolCallRequest tcr : toolCalls) {
            String result = toolResults.getOrDefault(tcr.getId(), "{}");
            followUpMessages.add(Message.builder()
                    .role(Message.Role.TOOL)
                    .toolCallId(tcr.getId())
                    .content(result)
                    .build());
        }

        ChatRequest followUpReq = new ChatRequest();
        followUpReq.setModel(model);
        followUpReq.setMessages(followUpMessages);
        followUpReq.setStream(false);

        return llmGatewayService.invoke(followUpReq, 120000L);
    }

    @Override
    public List<ToolCallRequest> parseToolCalls(String response) {
        List<ToolCallRequest> result = new ArrayList<>();
        if (response == null || response.isBlank()) {
            return result;
        }

        try {
            JsonNode root = objectMapper.readTree(response.trim());

            // 尝试从 choices[0].message.tool_calls 解析
            JsonNode choices = root.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                JsonNode message = choices.get(0).path("message");
                JsonNode toolCalls = message.path("tool_calls");
                if (toolCalls.isArray()) {
                    for (JsonNode tc : toolCalls) {
                        JsonNode function = tc.path("function");
                        result.add(ToolCallRequest.builder()
                                .id(tc.path("id").asText("call_" + System.currentTimeMillis()))
                                .functionName(function.path("name").asText())
                                .arguments(function.path("arguments").asText())
                                .build());
                    }
                }
            }
        } catch (JsonProcessingException e) {
            // 非 JSON 响应，说明模型直接回答，没有工具调用
            log.debug("响应非工具调用格式，视为直接回答");
        }

        return result;
    }

    private Map<String, String> executeToolCalls(List<ToolCallRequest> toolCalls,
                                                  Map<String, Function<String, String>> toolFunctions) {
        Map<String, String> results = new LinkedHashMap<>();
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (ToolCallRequest tc : toolCalls) {
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                Function<String, String> func = toolFunctions.get(tc.getFunctionName());
                if (func == null) {
                    log.warn("未找到工具实现: {}", tc.getFunctionName());
                    results.put(tc.getId(), "{\"error\":\"tool not found: " + tc.getFunctionName() + "\"}");
                    return;
                }
                try {
                    String result = func.apply(tc.getArguments());
                    results.put(tc.getId(), result);
                } catch (Exception e) {
                    log.error("工具执行失败: name={}, error={}", tc.getFunctionName(), e.getMessage());
                    results.put(tc.getId(), "{\"error\":\"" + e.getMessage() + "\"}");
                }
            });
            futures.add(future);
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        return results;
    }
}
