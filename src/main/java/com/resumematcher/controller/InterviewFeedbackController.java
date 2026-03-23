package com.resumematcher.controller;

import com.resumematcher.dto.InterviewFeedbackRequest;
import com.resumematcher.dto.InterviewFeedbackResponse;
import com.resumematcher.service.InterviewFeedbackService;
import com.resumematcher.utils.DocumentParser;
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
import java.util.Map;

@RestController
@RequestMapping("/api/v1/interviews")
@LoginRequired
public class InterviewFeedbackController {

    private static final Logger log = LoggerFactory.getLogger(InterviewFeedbackController.class);

    private final InterviewFeedbackService feedbackService;
    private final DocumentParser documentParser;

    public InterviewFeedbackController(InterviewFeedbackService feedbackService,
                                       DocumentParser documentParser) {
        this.feedbackService = feedbackService;
        this.documentParser = documentParser;
    }

    /**
     * Submit an interview transcript FILE for AI analysis.
     * Accepts PDF, DOCX, DOC, or TXT transcript upload along with other metadata as form params.
     *
     * Usage (multipart/form-data):
     *   - transcriptFile (required): PDF/DOCX/DOC/TXT file
     *   - jobId (required): Long
     *   - candidateId (required): Long
     *   - roundName (required): String
     *   - roundNumber (optional): Integer
     *   - roundType (optional): String (TECHNICAL, BEHAVIORAL, SYSTEM_DESIGN, HR, CULTURAL_FIT)
     *   - interviewerName (optional): String
     */
    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<InterviewFeedbackResponse> analyzeInterviewFromFile(
            @RequestParam("transcriptFile") MultipartFile transcriptFile,
            @RequestParam("jobId") Long jobId,
            @RequestParam("candidateId") Long candidateId,
            @RequestParam("roundName") String roundName,
            @RequestParam(value = "roundNumber", required = false) Integer roundNumber,
            @RequestParam(value = "roundType", required = false) String roundType,
            @RequestParam(value = "interviewerName", required = false) String interviewerName) {

        log.info("POST /api/v1/interviews/analyze (file upload) - job={} candidate={} round='{}' file={}",
                jobId, candidateId, roundName, transcriptFile.getOriginalFilename());

        // Parse transcript text from uploaded file
        String transcriptText = documentParser.extractText(transcriptFile, "transcript");

        // Build the request DTO
        InterviewFeedbackRequest request = new InterviewFeedbackRequest();
        request.setJobId(jobId);
        request.setCandidateId(candidateId);
        request.setTranscript(transcriptText);
        request.setRoundName(roundName);
        request.setRoundNumber(roundNumber);
        request.setRoundType(roundType);
        request.setInterviewerName(interviewerName);

        InterviewFeedbackResponse response = feedbackService.analyzeInterview(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Submit an interview transcript as JSON text for AI analysis.
     * Returns candidate evaluation + interviewer performance rating.
     */
    @PostMapping(value = "/analyze", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<InterviewFeedbackResponse> analyzeInterviewFromJson(
            @Valid @RequestBody InterviewFeedbackRequest request) {
        log.info("POST /api/v1/interviews/analyze (JSON) - job={} candidate={} round='{}'",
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
