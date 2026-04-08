package com.resumematcher.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig implements AsyncConfigurer {

    private static final Logger log = LoggerFactory.getLogger(AsyncConfig.class);

    // Cached handler instance — no need to allocate a new object on every call.
    private static final AsyncUncaughtExceptionHandler UNCAUGHT_EXCEPTION_HANDLER =
            (Throwable ex, Method method, Object... params) ->
                    log.error("Async exception in {}: {}", method.getName(), ex.getMessage(), ex);

    // The executor is kept as a field so that getAsyncExecutor() always returns
    // the same instance instead of creating a new ThreadPoolTaskExecutor each time.
    private Executor matchingTaskExecutorInstance;

    @Bean(name = "matchingTaskExecutor")
    public Executor matchingTaskExecutor() {
        if (matchingTaskExecutorInstance == null) {
            ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
            executor.setCorePoolSize(4);
            executor.setMaxPoolSize(8);
            executor.setQueueCapacity(50);
            executor.setThreadNamePrefix("matching-");
            executor.setRejectedExecutionHandler((r, e) ->
                    log.error("Matching task rejected \u2014 queue full. Consider scaling."));
            executor.initialize();
            matchingTaskExecutorInstance = executor;
        }
        return matchingTaskExecutorInstance;
    }

    @Override
    public Executor getAsyncExecutor() {
        // Returns the cached @Bean singleton rather than constructing a new executor.
        return matchingTaskExecutor();
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        // Returns a pre-allocated static handler — no object created per call.
        return UNCAUGHT_EXCEPTION_HANDLER;
    }
}
