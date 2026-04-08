package com.resumematcher.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Interceptor that checks for @LoginRequired annotation on controllers/methods
 * and validates the JWT token from the Authorization header.
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);
    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final int BEARER_PREFIX_LEN = BEARER_PREFIX.length();

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    /**
     * Cache of per-HandlerMethod annotation resolution results to avoid repeated
     * reflection on every request.
     */
    private final ConcurrentHashMap<HandlerMethod, Boolean> loginRequiredCache =
            new ConcurrentHashMap<>();

    public JwtInterceptor(JwtUtil jwtUtil, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {

        // Only intercept controller methods
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // Check if @LoginRequired is present on the method or the class.
        // Result is cached to avoid reflection on every request.
        boolean loginRequired = loginRequiredCache.computeIfAbsent(
                handlerMethod,
                hm -> hm.hasMethodAnnotation(LoginRequired.class)
                        || hm.getBeanType().isAnnotationPresent(LoginRequired.class)
        );

        if (!loginRequired) {
            return true; // No auth needed for this endpoint
        }

        // Extract token from Authorization header
        String authHeader = request.getHeader(AUTH_HEADER);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.warn("Missing or invalid Authorization header for {}", request.getRequestURI());
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Missing or invalid Authorization header. Use: Bearer <token>");
            return false;
        }

        // Avoid trim() allocation for the common well-formed case.
        String token = authHeader.substring(BEARER_PREFIX_LEN);
        if (!token.isEmpty() && (token.charAt(0) == ' ' || token.charAt(token.length() - 1) == ' ')) {
            token = token.trim();
        }

        if (token.isEmpty()) {
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "JWT token is empty");
            return false;
        }

        // Validate token
        Claims claims = jwtUtil.validateToken(token);

        if (claims == null) {
            log.warn("Invalid JWT token for request: {}", request.getRequestURI());
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired JWT token. Please login again.");
            return false;
        }

        // Store user info in request attributes for downstream use
        request.setAttribute("currentUserId", claims.get("userId", Long.class));
        request.setAttribute("currentUserEmail", claims.getSubject());
        request.setAttribute("currentUserName", claims.get("fullName", String.class));
        request.setAttribute("currentUserRole", claims.get("role", String.class));

        log.debug("Authenticated user: {} for {}", claims.getSubject(), request.getRequestURI());
        return true;
    }

    /**
     * Serialises a typed error POJO instead of allocating a HashMap per call,
     * reducing heap pressure and allowing faster Jackson serialisation.
     */
    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(
                objectMapper.writeValueAsString(new ErrorResponse(status, "Unauthorized", message))
        );
    }

    /**
     * Immutable POJO used for error serialisation. Using a typed object instead
     * of Map<String,Object> avoids boxing and HashMap allocation per error response.
     */
    private static final class ErrorResponse {
        public final int status;
        public final String error;
        public final String message;
        public final long timestamp;

        ErrorResponse(int status, String error, String message) {
            this.status = status;
            this.error = error;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
    }
}
