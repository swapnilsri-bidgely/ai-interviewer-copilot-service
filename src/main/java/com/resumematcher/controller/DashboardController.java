package com.resumematcher.controller;

import com.resumematcher.dto.DashboardResponse;
import com.resumematcher.security.LoginRequired;
import com.resumematcher.service.DashboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@LoginRequired
public class DashboardController {

    private static final Logger log = LoggerFactory.getLogger(DashboardController.class);

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * GET /api/v1/dashboard
     *
     * Returns the HR dashboard with:
     * - Summary cards (total jobs, candidates, matches, interviews, avg score)
     * - Top 10 matched candidates (by match score)
     * - 10 most recent resume uploads
     * - 10 most recent job postings with candidate counts
     */
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard() {
        log.info("GET /api/v1/dashboard");
        return ResponseEntity.ok(dashboardService.getDashboard());
    }
}
