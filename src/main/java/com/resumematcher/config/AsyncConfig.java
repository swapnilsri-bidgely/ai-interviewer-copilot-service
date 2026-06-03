package com.resumematcher.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig implements AsyncConfigurer {

    private static final Logger log = LoggerFactory.getLogger(AsyncConfig.class);

    // Cached so that getAsyncExecutor() always returns the same instance
    // regardless of whether CGLIB proxying is active.
    private final ThreadPoolTaskExecutor matchingExecutor = buildMatchingExecutor();

    private static ThreadPoolTaskExecutor buildMatchingExecutor() {
        int cpus = Runtime.getRuntime().availableProcessors();
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(cpus);
        executor.setMaxPoolSize(cpus * 2);
        executor.setQueueCapacity(50);
        executor.setKeepAliveSeconds(60);
        executor.setAllowCoreThreadTimeOut(true);
        executor.setThreadNamePrefix("matching-");
        executor.setRejectedExecutionHandler((r, e) ->
                log.error("Matching task rejected — queue full. Consider scaling."));
        executor.initialize();
        return executor;
    }

    @Bean(name = "matchingTaskExecutor")
    public Executor matchingTaskExecutor() {
        return matchingExecutor;
    }

    @Override
    public Executor getAsyncExecutor() {
        return matchingExecutor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) ->
                log.error("Async exception in {}: {}", method.getName(), ex.getMessage(), ex);
    }
}
