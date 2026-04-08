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

    // Single shared instance so that both the @Bean method and getAsyncExecutor()
    // return the same managed executor — avoids creating a leaked second thread pool.
    private ThreadPoolTaskExecutor matchingExecutor;

    @Bean(name = "matchingTaskExecutor")
    public Executor matchingTaskExecutor() {
        matchingExecutor = new ThreadPoolTaskExecutor();
        matchingExecutor.setCorePoolSize(4);
        matchingExecutor.setMaxPoolSize(8);
        matchingExecutor.setQueueCapacity(50);
        matchingExecutor.setKeepAliveSeconds(60);
        matchingExecutor.setThreadNamePrefix("matching-");
        matchingExecutor.setRejectedExecutionHandler((r, e) ->
                log.error("Matching task rejected — queue full. Consider scaling."));
        matchingExecutor.initialize();
        return matchingExecutor;
    }

    @Override
    public Executor getAsyncExecutor() {
        // Reuse the already-initialised bean instead of creating a new executor.
        if (matchingExecutor == null) {
            matchingTaskExecutor();
        }
        return matchingExecutor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        // Lambda replaces anonymous inner class to reduce unnecessary object allocation.
        return (ex, method, params) ->
                log.error("Async exception in {}: {}", method.getName(), ex.getMessage(), ex);
    }
}
