package org.ruoyi.chat.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 教学答疑模型配置（建议通过环境变量注入）。
 */
@Data
@Component
@ConfigurationProperties(prefix = "teaching.qa")
public class TeachingQaProperties {

    /**
     * DeepSeek API Host，例如：https://api.deepseek.com/
     */
    private String deepseekApiHost = "https://api.deepseek.com/";

    /**
     * DeepSeek 对话模型，例如：deepseek-chat
     */
    private String deepseekModel = "deepseek-chat";

    /**
     * DeepSeek API Key（优先环境变量注入，不建议写入配置文件）。
     */
    private String deepseekApiKey;

    /**
     * 是否启用本地检索模式（true: 仅基于 knowledge_fragment 检索，不依赖向量库）。
     */
    private boolean localRetrievalOnly = true;
}
