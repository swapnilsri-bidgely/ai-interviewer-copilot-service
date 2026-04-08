package com.resumematcher.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret:MyDefaultSuperSecretKeyForJWTTokenGenerationThatIsAtLeast256Bits}")
    private String secret;

    @Value("${jwt.expiration-ms:86400000}")  // 24 hours default
    private long expirationMs;

    private SecretKey secretKey;

    // Built once and reused; JwtParser is thread-safe after construction.
    private JwtParser jwtParser;

    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        // Build the parser once instead of rebuilding it on every validateToken() call.
        this.jwtParser = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build();
    }

    /**
     * Generate JWT token for an authenticated HR user.
     */
    public String generateToken(Long userId, String email, String fullName, String role) {
        // Use a single timestamp to avoid two System.currentTimeMillis() calls
        // and reduce the number of Date objects allocated.
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        Date expiry = new Date(nowMillis + expirationMs);

        return Jwts.builder()
                .setSubject(email)
                .claim("userId", userId)
                .claim("fullName", fullName)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Validate token and return claims. Returns null if invalid.
     * Callers that need multiple fields should capture the returned Claims
     * object and extract all required values from it, rather than calling
     * getEmailFromToken() and getUserIdFromToken() separately (which would
     * each parse the token again).
     */
    public Claims validateToken(String token) {
        try {
            // Reuse the pre-built, thread-safe JwtParser.
            return jwtParser
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.warn("JWT token expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("Unsupported JWT token: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("Malformed JWT token: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("Invalid JWT signature: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT claims string is empty: {}", e.getMessage());
        }
        return null;
    }

    /**
     * Extract email (subject) from token.
     */
    public String getEmailFromToken(String token) {
        Claims claims = validateToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * Extract userId from token.
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = validateToken(token);
        return claims != null ? claims.get("userId", Long.class) : null;
    }
}
