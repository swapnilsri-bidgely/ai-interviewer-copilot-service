package com.resumematcher.controller;

import com.resumematcher.dto.CandidateResponse;
import com.resumematcher.dto.DtoMapper;
import com.resumematcher.dto.MatchResultResponse;
import com.resumematcher.dto.ResumeUploadResponse;
import com.resumematcher.entity.Candidate;
import com.resumematcher.exception.ResourceNotFoundException;
import com.resumematcher.repository.CandidateRepository;
import com.resumematcher.service.MatchingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.resumematcher.security.LoginRequired;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@LoginRequired
public class CandidateController {

    private static final Logger log = LoggerFactory.getLogger(CandidateController.class);

    private final MatchingService matchingService;
    private final CandidateRepository candidateRepository;

    public CandidateController(MatchingService matchingService,
                               CandidateRepository candidateRepository) {
        this.matchingService = matchingService;
        this.candidateRepository = candidateRepository;
    }

    /**
     * Upload a resume for a specific job.
     * Triggers the full RAG + LLM matching pipeline.
     */
    @PostMapping(value = "/jobs/{jobId}/candidates/upload-resume",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MatchResultResponse> uploadResume(
            @PathVariable Long jobId,
            @RequestParam("file") MultipartFile file) {
        log.info("POST /jobs/{}/candidates/upload-resume - file: {} size: {}",
                jobId, file.getOriginalFilename(), file.getSize());

        MatchResultResponse result = matchingService.uploadAndMatch(jobId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    /**
     * Upload a resume asynchronously — returns immediately with acknowledgment.
     */
    @PostMapping(value = "/jobs/{jobId}/candidates/upload-resume-async",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeUploadResponse> uploadResumeAsync(
            @PathVariable Long jobId,
            @RequestParam("file") MultipartFile file) {
        log.info("POST /jobs/{}/candidates/upload-resume-async - file: {}", jobId, file.getOriginalFilename());

        matchingService.uploadAndMatchAsync(jobId, file);

        ResumeUploadResponse response = new ResumeUploadResponse(
                null, jobId, "PROCESSING",
                "Resume uploaded successfully. Analysis is in progress.");
        return ResponseEntity.accepted().body(response);
    }

    /**
     * Get candidate details by ID.
     */
    @GetMapping("/candidates/{id}")
    public ResponseEntity<CandidateResponse> getCandidate(@PathVariable Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate", "id", id));
        return ResponseEntity.ok(DtoMapper.toCandidateResponse(candidate));
    }

    /**
     * Get all match analysis results for a candidate.
     */
    @GetMapping("/candidates/{id}/analysis")
    public ResponseEntity<List<MatchResultResponse>> getCandidateAnalysis(@PathVariable Long id) {
        return ResponseEntity.ok(matchingService.getAnalysisForCandidate(id));
    }
}
