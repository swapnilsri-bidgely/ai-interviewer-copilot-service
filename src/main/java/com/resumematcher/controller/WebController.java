package com.resumematcher.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * MVC Controller that serves Thymeleaf pages.
 * All data fetching happens client-side via JavaScript calling the REST APIs.
 */
@Controller
public class WebController {

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/signup")
    public String signup() {
        return "signup";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    // ── Job Pages ───────────────────────────────────────────────────────

    @GetMapping("/jobs")
    public String jobList() {
        return "jobs/list";
    }

    @GetMapping("/jobs/create")
    public String createJob() {
        return "jobs/create";
    }

    @GetMapping("/jobs/{jobId}")
    public String jobDetails(@PathVariable Long jobId) {
        return "jobs/details";
    }

    @GetMapping("/jobs/{jobId}/edit")
    public String editJob(@PathVariable Long jobId) {
        return "jobs/edit";
    }

    @GetMapping("/jobs/{jobId}/upload")
    public String uploadResume(@PathVariable Long jobId) {
        return "jobs/upload";
    }

    @GetMapping("/jobs/{jobId}/top-candidates")
    public String topCandidates(@PathVariable Long jobId) {
        return "jobs/top-candidates";
    }

    // ── Candidate Pages ─────────────────────────────────────────────────

    @GetMapping("/candidates/{candidateId}")
    public String candidateAnalysis(@PathVariable Long candidateId) {
        return "candidates/analysis";
    }

    // ── Interviewer Pages ────────────────────────────────────────────────

    @GetMapping("/interviewers")
    public String interviewerList() {
        return "interviewers/list";
    }

    @GetMapping("/interviewers/create")
    public String createInterviewer() {
        return "interviewers/create";
    }

    @GetMapping("/interviewers/{interviewerId}")
    public String interviewerDetails(@PathVariable Long interviewerId) {
        return "interviewers/details";
    }

    @GetMapping("/interviewers/{interviewerId}/edit")
    public String editInterviewer(@PathVariable Long interviewerId) {
        return "interviewers/edit";
    }

    // ── Interview Feedback Pages ──────────────────────────────────────────

    @GetMapping("/interviews")
    public String interviewList() {
        return "interviews/list";
    }

    @GetMapping("/interviews/analyze")
    public String analyzeInterview() {
        return "interviews/analyze";
    }

    @GetMapping("/interviews/{feedbackId}")
    public String interviewFeedbackDetail(@PathVariable Long feedbackId) {
        return "interviews/detail";
    }
}
