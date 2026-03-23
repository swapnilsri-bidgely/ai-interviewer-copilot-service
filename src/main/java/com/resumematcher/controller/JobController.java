package com.resumematcher.controller;

import com.resumematcher.dto.JobRequest;
import com.resumematcher.dto.JobResponse;
import com.resumematcher.dto.MatchResultResponse;
import com.resumematcher.service.JobService;
import com.resumematcher.service.MatchingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.resumematcher.security.LoginRequired;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
@LoginRequired
public class JobController {

    private static final Logger log = LoggerFactory.getLogger(JobController.class);

    private final JobService jobService;
    private final MatchingService matchingService;

    public JobController(JobService jobService, MatchingService matchingService) {
        this.jobService = jobService;
        this.matchingService = matchingService;
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(@Valid @RequestBody JobRequest request) {
        log.info("POST /api/v1/jobs - Creating job: {}", request.getTitle());
        JobResponse response = jobService.createJob(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Create a job by uploading a JD file (PDF/DOCX/TXT).
     * The file content becomes the job description; skills are auto-extracted.
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<JobResponse> createJobFromFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "experienceRequired", required = false) String experienceRequired,
            @RequestParam(value = "location", required = false) String location) {
        log.info("POST /api/v1/jobs/upload - Creating job from file: {}", file.getOriginalFilename());
        JobResponse response = jobService.createJobFromFile(file, title, department, experienceRequired, location);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobResponse> updateJob(@PathVariable Long id,
                                                  @Valid @RequestBody JobRequest request) {
        log.info("PUT /api/v1/jobs/{} - Updating job", id);
        return ResponseEntity.ok(jobService.updateJob(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {
        log.info("DELETE /api/v1/jobs/{}", id);
        jobService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }

    // ── Candidate match endpoints scoped under /jobs ──────────────────

    @GetMapping("/{jobId}/candidates")
    public ResponseEntity<List<MatchResultResponse>> getCandidatesForJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(matchingService.getCandidatesForJob(jobId));
    }

    @GetMapping("/{jobId}/top-matches")
    public ResponseEntity<List<MatchResultResponse>> getTopMatches(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(matchingService.getTopMatches(jobId, limit));
    }
}
