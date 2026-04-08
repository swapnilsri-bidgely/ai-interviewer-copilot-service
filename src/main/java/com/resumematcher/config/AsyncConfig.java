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

    // Single handler instance — allocated once, reused on every call.
    private static final AsyncUncaughtExceptionHandler UNCAUGHT_HANDLER =
            (ex, method, params) ->
                    log.error("Async exception in {}: {}", method.getName(), ex.getMessage(), ex);

    // Cached executor so that getAsyncExecutor() never constructs a second pool.
    private ThreadPoolTaskExecutor matchingExecutor;

    @Bean(name = "matchingTaskExecutor")
    public Executor matchingTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("matching-");
        executor.setRejectedExecutionHandler((r, e) ->
                log.error("Matching task rejected — queue full. Consider scaling."));
        executor.initialize();
        this.matchingExecutor = executor;
        return executor;
    }

    @Override
    public Executor getAsyncExecutor() {
        // Return the already-initialised singleton instead of constructing a new one.
        if (matchingExecutor == null) {
            matchingTaskExecutor();
        }
        return matchingExecutor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return UNCAUGHT_HANDLER;
    }
}
