package com.hisn.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Async Configuration - إعدادات المعالجة غير المتزامنة
 * 
 * This configuration sets up async processing for background tasks
 * like sending notifications and processing recommendations.
 * 
 * @author Hisn Platform Team
 * @version 1.0
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Task executor bean for async operations
     * فئة منفذ المهام للمعالجة غير المتزامنة
     * 
     * @return Executor instance
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("Hisn-Async-");
        executor.initialize();
        return executor;
    }
}
