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

/**
 * Simple rate limiter to protect LLM API usage.
 * In production, use a distributed rate limiter (Redis + Bucket4j).
 */
@Component
@Order(1)
public class RateLimitFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    // Pre-computed constants to avoid repeated allocation in the hot path
    private static final String RATE_LIMITED_PATH_PREFIX = "/upload-resume";
    private static final String CONTENT_TYPE_JSON = "application/json";
    private static final String RATE_LIMIT_ERROR_BODY =
            "{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Please retry later.\"}";

    private final RateLimiter rateLimiter;

    public RateLimitFilter(@Value("${rate-limit.requests-per-second:5}") double rps) {
        this.rateLimiter = RateLimiter.create(rps);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String path = httpRequest.getRequestURI();

        // Only rate-limit the resume upload (LLM-heavy) endpoints.
        // Use startsWith for an O(prefix-length) check instead of O(n) contains().
        if (path.startsWith(RATE_LIMITED_PATH_PREFIX)) {
            if (!rateLimiter.tryAcquire()) {
                log.warn("Rate limit exceeded for {} from {}", path, httpRequest.getRemoteAddr());
                HttpServletResponse httpResponse = (HttpServletResponse) response;
                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.setContentType(CONTENT_TYPE_JSON);
                httpResponse.getWriter().write(RATE_LIMIT_ERROR_BODY);
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
