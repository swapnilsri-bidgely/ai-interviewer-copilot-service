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

    // Built once and reused — parser construction is not free
    private JwtParser jwtParser;

    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.jwtParser = Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build();
    }

    /**
     * Generate JWT token for an authenticated HR user.
     */
    public String generateToken(Long userId, String email, String fullName, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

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
     * The pre-built parser is reused to avoid repeated object allocation
     * and to perform cryptographic verification only once per call.
     */
    public Claims validateToken(String token) {
        try {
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
     * Extract email (subject) from already-validated claims.
     * Callers should invoke validateToken once and pass the result here
     * to avoid parsing and verifying the token a second time.
     */
    public String getEmailFromClaims(Claims claims) {
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * Extract userId from already-validated claims.
     * Callers should invoke validateToken once and pass the result here
     * to avoid parsing and verifying the token a second time.
     */
    public Long getUserIdFromClaims(Claims claims) {
        return claims != null ? claims.get("userId", Long.class) : null;
    }

    /**
     * Convenience method: extract email directly from a raw token.
     * NOTE: this parses the token once; if you also need other fields
     * prefer calling validateToken() once and using the Claims accessors.
     */
    public String getEmailFromToken(String token) {
        Claims claims = validateToken(token);
        return getEmailFromClaims(claims);
    }

    /**
     * Convenience method: extract userId directly from a raw token.
     * NOTE: this parses the token once; if you also need other fields
     * prefer calling validateToken() once and using the Claims accessors.
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = validateToken(token);
        return getUserIdFromClaims(claims);
    }
}
