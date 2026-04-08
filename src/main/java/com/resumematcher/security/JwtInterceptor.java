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
import java.io.PrintWriter;

/**
 * Interceptor that checks for @LoginRequired annotation on controllers/methods
 * and validates the JWT token from the Authorization header.
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);
    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    // Pre-compute once to avoid repeated String.length() calls in the hot path
    private static final int BEARER_PREFIX_LENGTH = BEARER_PREFIX.length();

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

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

        // Check if @LoginRequired is present on the method or the class
        boolean loginRequired = handlerMethod.hasMethodAnnotation(LoginRequired.class)
                || handlerMethod.getBeanType().isAnnotationPresent(LoginRequired.class);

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

        // Avoid trim() allocation when not needed: check length first, then strip lazily
        String token = authHeader.substring(BEARER_PREFIX_LENGTH);
        // Only trim (potentially allocating) if there actually is surrounding whitespace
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
     * Writes a JSON error body without allocating a HashMap on every call.
     * Uses Jackson's ObjectNode (pooled internally by ObjectMapper) instead.
     */
    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");

        // ObjectNode avoids HashMap allocation; createObjectNode() reuses the mapper's node factory
        ObjectNode error = objectMapper.createObjectNode();
        error.put("status", status);
        error.put("error", "Unauthorized");
        error.put("message", message);
        error.put("timestamp", System.currentTimeMillis());

        PrintWriter writer = response.getWriter();
        objectMapper.writeValue(writer, error);
        writer.flush();
    }
}
