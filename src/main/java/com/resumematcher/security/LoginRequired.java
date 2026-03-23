package com.resumematcher.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation to protect controller classes or individual methods.
 * When applied, requests without a valid JWT token in the Authorization header
 * will be rejected with 401 Unauthorized.
 *
 * Can be applied at:
 * - Class level: all endpoints in the controller require authentication
 * - Method level: only that specific endpoint requires authentication
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginRequired {
}
