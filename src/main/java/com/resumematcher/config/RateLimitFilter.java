package com.resumematcher.config;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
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
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Simple rate limiter to protect LLM API usage.
 * In production, use a distributed rate limiter (Redis + Bucket4j).
 */
@Component
@Order(1)
public class RateLimitFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    // Pre-built constant — avoids constructing the same string on every rejection.
    private static final String RATE_LIMIT_RESPONSE =
            "{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Please retry later.\"}";

    private static final String RATE_LIMITED_PATH_PREFIX = "/upload-resume";

    // Per-IP rate limiters held in a bounded cache (max 10 000 entries, evict after 10 min idle).
    // This eliminates cross-client token contention and reduces lock scope to a single IP.
    private final LoadingCache<String, RateLimiter> rateLimiters;
    private final double rps;

    public RateLimitFilter(@Value("${rate-limit.requests-per-second:5}") double rps) {
        this.rps = rps;
        this.rateLimiters = CacheBuilder.newBuilder()
                .maximumSize(10_000)
                .expireAfterAccess(10, TimeUnit.MINUTES)
                .build(new CacheLoader<String, RateLimiter>() {
                    @Override
                    public RateLimiter load(String key) {
                        return RateLimiter.create(rps);
                    }
                });
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Hoist both casts unconditionally — cheap and keeps the hot path clean.
        HttpServletRequest  httpRequest  = (HttpServletRequest)  request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI();

        // Use startsWith for precise, early-exit matching instead of contains().
        if (path.startsWith(RATE_LIMITED_PATH_PREFIX)) {
            String clientIp = httpRequest.getRemoteAddr();
            RateLimiter limiter;
            try {
                limiter = rateLimiters.get(clientIp);
            } catch (ExecutionException e) {
                // Fallback: create on the spot; should never happen with the simple loader above.
                limiter = RateLimiter.create(rps);
            }

            if (!limiter.tryAcquire()) {
                log.warn("Rate limit exceeded for {} from {}", path, clientIp);
                httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write(RATE_LIMIT_RESPONSE);
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
