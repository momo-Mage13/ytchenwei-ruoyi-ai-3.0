package com.ruoyi.edu;

import org.mybatis.spring.annotation.MapperScan;
import org.ruoyi.common.core.service.ConfigService;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@SpringBootConfiguration
@EnableAutoConfiguration(exclude = {
    org.ruoyi.common.mail.config.MailConfig.class,
    org.ruoyi.common.security.config.SecurityConfig.class,
    org.ruoyi.common.security.handler.AllUrlHandler.class,
    org.ruoyi.common.security.handler.GlobalExceptionHandler.class,
    org.ruoyi.common.redis.config.RedisConfig.class,
    org.ruoyi.common.satoken.config.SaTokenConfig.class,
    org.ruoyi.common.doc.config.SpringDocConfig.class,
    org.ruoyi.common.translation.config.TranslationConfig.class,
    org.ruoyi.common.translation.core.impl.DeptNameTranslationImpl.class,
    org.ruoyi.common.translation.core.impl.DictTypeTranslationImpl.class,
    org.ruoyi.common.translation.core.impl.OssUrlTranslationImpl.class,
    org.ruoyi.common.translation.core.impl.UserNameTranslationImpl.class,
    org.springframework.boot.actuate.autoconfigure.health.HealthContributorAutoConfiguration.class,
    org.springframework.boot.actuate.autoconfigure.jdbc.DataSourceHealthContributorAutoConfiguration.class
})
@ComponentScan(basePackages = "com.ruoyi.edu")
@MapperScan("com.ruoyi.edu.mapper")
public class EduTestApplication {

    @Bean
    public ConfigService configService() {
        return (category, configKey) -> "";
    }
}

