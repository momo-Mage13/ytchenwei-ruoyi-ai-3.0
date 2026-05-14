package org.ruoyi.system.runner;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.ruoyi.system.service.ISysOssConfigService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 初始化 system 模块对应业务数据
 *
 * @author Lion Li
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class SystemApplicationRunner implements ApplicationRunner {

    private final ISysOssConfigService ossConfigService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            ossConfigService.init();
            log.info("初始化OSS配置成功");
        } catch (Exception e) {
            log.error("初始化OSS配置失败，但不影响应用启动: {}", e.getMessage());
            // 不抛出异常，允许应用继续启动
        }
    }

}
