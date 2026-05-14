package org.ruoyi.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 模型返回的工具调用请求
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ToolCallRequest {

    /**
     * 工具调用ID
     */
    private String id;

    /**
     * 要调用的函数名
     */
    private String functionName;

    /**
     * 函数参数（JSON 字符串）
     */
    private String arguments;
}
