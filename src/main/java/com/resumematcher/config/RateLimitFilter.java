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
import java.nio.charset.StandardCharsets;

/**
 * Simple rate limiter to protect LLM API usage.
 * In production, use a distributed rate limiter (Redis + Bucket4j).
 */
@Component
@Order(1)
public class RateLimitFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    private static final String RATE_LIMITED_PATH_PREFIX = "/upload-resume";
    private static final byte[] RATE_LIMIT_RESPONSE_BODY =
            "{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Please retry later.\"}"
                    .getBytes(StandardCharsets.UTF_8);

    private final RateLimiter rateLimiter;

    public RateLimitFilter(@Value("${rate-limit.requests-per-second:5}") double rps) {
        this.rateLimiter = RateLimiter.create(rps);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String path = httpRequest.getRequestURI();

        // Only rate-limit the resume upload (LLM-heavy) endpoints
        if (path.startsWith(RATE_LIMITED_PATH_PREFIX) || path.contains("/" + RATE_LIMITED_PATH_PREFIX)) {
            if (!rateLimiter.tryAcquire()) {
                log.warn("Rate limit exceeded for {} from {}", path, httpRequest.getRemoteAddr());
                HttpServletResponse httpResponse = (HttpServletResponse) response;
                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.setContentLength(RATE_LIMIT_RESPONSE_BODY.length);
                httpResponse.getOutputStream().write(RATE_LIMIT_RESPONSE_BODY);
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
