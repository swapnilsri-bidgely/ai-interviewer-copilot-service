package com.resumematcher.controller;

import com.resumematcher.dto.InterviewFeedbackRequest;
import com.resumematcher.dto.InterviewFeedbackResponse;
import com.resumematcher.service.InterviewFeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/interviews")
public class InterviewFeedbackController {

    private static final Logger log = LoggerFactory.getLogger(InterviewFeedbackController.class);

    private final InterviewFeedbackService feedbackService;

    public InterviewFeedbackController(InterviewFeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    /**
     * Submit an interview transcript for AI analysis.
     * Returns candidate evaluation + interviewer performance rating.
     */
    @PostMapping("/analyze")
    public ResponseEntity<InterviewFeedbackResponse> analyzeInterview(
            @Valid @RequestBody InterviewFeedbackRequest request) {
        log.info("POST /api/v1/interviews/analyze - job={} candidate={} round='{}'",
                request.getJobId(), request.getCandidateId(), request.getRoundName());
        InterviewFeedbackResponse response = feedbackService.analyzeInterview(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get a specific feedback by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<InterviewFeedbackResponse> getFeedback(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.getFeedbackById(id));
    }

    /**
     * Get all interview feedback for a specific job.
     */
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<InterviewFeedbackResponse>> getFeedbackByJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(feedbackService.getFeedbackByJob(jobId));
    }

    /**
     * Get all interview feedback for a specific candidate.
     */
    @GetMapping("/candidate/{candidateId}")
    public ResponseEntity<List<InterviewFeedbackResponse>> getFeedbackByCandidate(
            @PathVariable Long candidateId) {
        return ResponseEntity.ok(feedbackService.getFeedbackByCandidate(candidateId));
    }

    /**
     * Get full interview journey for a candidate on a specific job (all rounds).
     */
    @GetMapping("/job/{jobId}/candidate/{candidateId}")
    public ResponseEntity<List<InterviewFeedbackResponse>> getFeedbackByJobAndCandidate(
            @PathVariable Long jobId, @PathVariable Long candidateId) {
        return ResponseEntity.ok(feedbackService.getFeedbackByJobAndCandidate(jobId, candidateId));
    }

    /**
     * Get interviewer performance report — aggregated scores, bias breakdown,
     * improvement suggestions across all their conducted interviews.
     */
    @GetMapping("/interviewer/{interviewerName}/report")
    public ResponseEntity<Map<String, Object>> getInterviewerReport(
            @PathVariable String interviewerName) {
        log.info("GET /api/v1/interviews/interviewer/{}/report", interviewerName);
        return ResponseEntity.ok(feedbackService.getInterviewerReport(interviewerName));
    }
}
