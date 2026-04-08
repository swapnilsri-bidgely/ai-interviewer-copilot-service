package com.resumematcher.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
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

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    /**
     * Cache of per-HandlerMethod login-required flag to avoid repeated reflection
     * on every request. HandlerMethod instances are Spring singletons, so the
     * boolean result is stable for the lifetime of the application.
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

        // Cache the annotation-presence result to avoid repeated reflection per request
        boolean loginRequired = loginRequiredCache.computeIfAbsent(handlerMethod,
                hm -> hm.hasMethodAnnotation(LoginRequired.class)
                        || hm.getBeanType().isAnnotationPresent(LoginRequired.class));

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

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();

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
     * Writes a JSON error response. Uses an ObjectNode (reused schema, minimal
     * allocation) instead of a new HashMap on every call.
     */
    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");

        // ObjectNode avoids HashMap + entry-set allocation; only timestamp varies per call
        ObjectNode error = objectMapper.createObjectNode();
        error.put("status", status);
        error.put("error", "Unauthorized");
        error.put("message", message);
        error.put("timestamp", System.currentTimeMillis());

        objectMapper.writeValue(response.getWriter(), error);
    }
}
