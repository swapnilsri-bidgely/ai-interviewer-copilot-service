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

    // Single, stateless handler instance — allocated once, never GC'd prematurely.
    private static final AsyncUncaughtExceptionHandler UNCAUGHT_EXCEPTION_HANDLER =
            (Throwable ex, Method method, Object... params) ->
                    log.error("Async exception in {}: {}", method.getName(), ex.getMessage(), ex);

    // Hold a reference so getAsyncExecutor() returns the very same managed bean.
    private ThreadPoolTaskExecutor matchingExecutor;

    @Bean(name = "matchingTaskExecutor")
    public Executor matchingTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(50);
        executor.setKeepAliveSeconds(60);          // release idle threads above core size
        executor.setThreadNamePrefix("matching-");
        executor.setRejectedExecutionHandler((r, e) ->
                log.error("Matching task rejected — queue full. Consider scaling."));
        executor.initialize();
        this.matchingExecutor = executor;
        return executor;
    }

    @Override
    public Executor getAsyncExecutor() {
        // Return the already-initialised bean; do NOT call matchingTaskExecutor() again
        // to avoid creating a second, unmanaged thread pool.
        return matchingExecutor;
    }

    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return UNCAUGHT_EXCEPTION_HANDLER;
    }
}
