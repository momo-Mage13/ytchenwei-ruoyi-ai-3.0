package org.ruoyi.mcp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * MCP启动配置类 - 已禁用自动启动
 * 原因：数据库中存在错误的MCP配置数据（server_name='陈', command='11'）
 * 修复方法：执行 D:\Agent\script\sql\fix_mcp_urgent.sql 清理数据库后，再启用此类
 */
@Component
@ConditionalOnProperty(name = "mcp.auto-start", havingValue = "true", matchIfMissing = false)
public class McpStartupConfig {

    @Value("${mcp.auto-start:false}")
    private boolean autoStart;

    // 暂时禁用所有方法，避免启动时执行
    /*
    @Autowired
    private McpToolManagementService mcpToolManagementService;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        // 应用启动时自动初始化 MCP 工具
        try {
            System.out.println("Starting MCP tools initialization...");
            
            // 检查是否启用 MCP 功能
            // 如果数据库配置有问题，可以暂时注释掉下面这行
            mcpToolManagementService.initializeMcpTools();
            
            System.out.println("MCP tools initialization completed successfully");
        } catch (Exception e) {
            System.err.println("Failed to initialize MCP tools: " + e.getMessage());
            System.err.println("MCP initialization error details:");
            e.printStackTrace();
            // 不抛出异常，允许应用继续启动
        }
    }
    */
}
