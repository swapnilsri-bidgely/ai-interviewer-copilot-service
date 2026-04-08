package com.resumematcher.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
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
import java.util.concurrent.TimeUnit;

/**
 * Simple rate limiter to protect LLM API usage.
 * In production, use a distributed rate limiter (Redis + Bucket4j).
 */
@Component
@Order(1)
public class RateLimitFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    private static final String RATE_LIMITED_PATH = "/upload-resume";
    private static final String ERROR_BODY =
            "{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Please retry later.\"}";
    private static final String CONTENT_TYPE_JSON = "application/json";

    /** Maximum distinct IPs tracked in memory before least-recently-used eviction. */
    private static final int MAX_CLIENTS = 10_000;

    private final double rps;
    // Per-IP rate limiters; automatically evicted after 10 minutes of inactivity.
    private final Cache<String, RateLimiter> clientLimiters;

    public RateLimitFilter(@Value("${rate-limit.requests-per-second:5}") double rps) {
        this.rps = rps;
        this.clientLimiters = Caffeine.newBuilder()
                .maximumSize(MAX_CLIENTS)
                .expireAfterAccess(10, TimeUnit.MINUTES)
                .build();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String path = httpRequest.getRequestURI();

        // Only rate-limit the resume upload (LLM-heavy) endpoints.
        // Check length first to short-circuit before the more expensive contains().
        if (path.length() >= RATE_LIMITED_PATH.length() && path.contains(RATE_LIMITED_PATH)) {
            String clientIp = httpRequest.getRemoteAddr();
            RateLimiter limiter = clientLimiters.get(clientIp, ip -> RateLimiter.create(rps));
            if (!limiter.tryAcquire()) {
                log.warn("Rate limit exceeded for {} from {}", path, clientIp);
                HttpServletResponse httpResponse = (HttpServletResponse) response;
                httpResponse.setContentType(CONTENT_TYPE_JSON);
                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.getWriter().write(ERROR_BODY);
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
