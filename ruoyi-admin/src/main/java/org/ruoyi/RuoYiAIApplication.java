package org.ruoyi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;
import org.redisson.spring.starter.RedissonAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"org.ruoyi", "org.ruoyi.aihuman"}, exclude = {
        RedissonAutoConfiguration.class,
        RedisAutoConfiguration.class,
        RedisRepositoriesAutoConfiguration.class
})
@EnableScheduling
@EnableAsync
public class RuoYiAIApplication {

    public static void main(String[] args) {
        try {
            SpringApplication application = new SpringApplication(RuoYiAIApplication.class);
            application.setApplicationStartup(new BufferingApplicationStartup(2048));
            application.run(args);
            System.out.println("(♥◠‿◠)ﾉﾞ  RuoYiAI启动成功   ლ(´ڡ`ლ)ﾞ");
        } catch (Exception e) {
            System.err.println("RuoYiAI启动失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}