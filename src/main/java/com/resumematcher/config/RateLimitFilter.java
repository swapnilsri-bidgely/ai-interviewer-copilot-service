package com.resumematcher.config;

import com.google.common.util.concurrent.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple rate limiter to protect LLM API usage.
 * In production, use a distributed rate limiter (Redis + Bucket4j).
 */
@Component
@Order(1)
public class RateLimitFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    // Pre-computed constants to avoid repeated string allocation / resolution in the hot path
    private static final String RATE_LIMITED_PATH = "/upload-resume";
    private static final String ERROR_BODY =
            "{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Please retry later.\"}";
    private static final String CONTENT_TYPE_JSON = "application/json";

    // Per-IP rate limiters to avoid a single global lock serialising all concurrent requests.
    // ConcurrentHashMap.computeIfAbsent is used for lock-free happy-path access.
    // NOTE: In production replace with a bounded Caffeine cache to prevent unbounded growth.
    private final ConcurrentHashMap<String, RateLimiter> perIpLimiters = new ConcurrentHashMap<>();
    private final double rps;

    public RateLimitFilter(@Value("${rate-limit.requests-per-second:5}") double rps) {
        this.rps = rps;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String path = httpRequest.getRequestURI();

        // Only rate-limit the resume upload (LLM-heavy) endpoints
        if (path.contains(RATE_LIMITED_PATH)) {
            String remoteAddr = httpRequest.getRemoteAddr();
            // computeIfAbsent is effectively lock-free for existing keys
            RateLimiter limiter = perIpLimiters.computeIfAbsent(
                    remoteAddr, ip -> RateLimiter.create(rps));

            if (!limiter.tryAcquire()) {
                log.warn("Rate limit exceeded for {} from {}", path, remoteAddr);
                HttpServletResponse httpResponse = (HttpServletResponse) response;
                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.setContentType(CONTENT_TYPE_JSON);
                httpResponse.getWriter().write(ERROR_BODY);
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
