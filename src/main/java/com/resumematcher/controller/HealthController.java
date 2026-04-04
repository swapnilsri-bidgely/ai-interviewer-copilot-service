package com.resumematcher.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    // Pre-built, immutable response for /ping — allocated once at class-load time.
    private static final ResponseEntity<String> PING_RESPONSE =
            ResponseEntity.ok("pong");

    // Pre-built, immutable response for /health — allocated once at class-load time.
    private static final ResponseEntity<Map<String, Object>> HEALTH_RESPONSE;

    static {
        Map<String, Object> status = new LinkedHashMap<>(4, 1f);
        status.put("status", "UP");
        status.put("service", "ai-interviewer-copilot-service");
        status.put("version", "1.0.0");
        HEALTH_RESPONSE = ResponseEntity.ok(Collections.unmodifiableMap(status));
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return PING_RESPONSE;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return HEALTH_RESPONSE;
    }
}
