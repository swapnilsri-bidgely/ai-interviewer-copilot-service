package com.resumematcher.service;

import com.resumematcher.dto.*;
import com.resumematcher.entity.Candidate;
import com.resumematcher.entity.InterviewFeedback;
import com.resumematcher.entity.Job;
import com.resumematcher.exception.ResourceNotFoundException;
import com.resumematcher.llm.LLMService;
import com.resumematcher.rag.RetrievalService;
import com.resumematcher.repository.CandidateRepository;
import com.resumematcher.repository.InterviewFeedbackRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class InterviewFeedbackService {

    private static final Logger log = LoggerFactory.getLogger(InterviewFeedbackService.class);

    private final InterviewFeedbackRepository feedbackRepository;
    private final CandidateRepository candidateRepository;
    private final JobService jobService;
    private final LLMService llmService;
    private final RetrievalService retrievalService;
    private final Counter feedbackCounter;

    public InterviewFeedbackService(InterviewFeedbackRepository feedbackRepository,
                                    CandidateRepository candidateRepository,
                                    JobService jobService,
                                    LLMService llmService,
                                    RetrievalService retrievalService,
                                    MeterRegistry registry) {
        this.feedbackRepository = feedbackRepository;
        this.candidateRepository = candidateRepository;
        this.jobService = jobService;
        this.llmService = llmService;
        this.retrievalService = retrievalService;
        this.feedbackCounter = Counter.builder("interview.feedback.total")
                .description("Total interview feedback analyses performed")
                .register(registry);
    }

    /**
     * Full pipeline: accept transcript → build JD context → LLM analysis
     * → store feedback with both candidate and interviewer evaluations.
     */
    public InterviewFeedbackResponse analyzeInterview(InterviewFeedbackRequest request) {
        log.info("Starting interview analysis: jobId={} candidateId={} round='{}'",
                request.getJobId(), request.getCandidateId(), request.getRoundName());

        // 1. Validate job and candidate exist
        Job job = jobService.findJobOrThrow(request.getJobId());
        Candidate candidate = candidateRepository.findById(request.getCandidateId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate", "id", request.getCandidateId()));

        // 2. Build JD context for the LLM
        String jobContext = retrievalService.buildJobContext(job);

        // 3. Send to LLM for dual analysis (candidate + interviewer)
        InterviewAnalysisLLMResult analysis = llmService.analyzeInterview(
                jobContext,
                request.getTranscript(),
                request.getRoundType(),
                request.getInterviewerName());

        // 4. Build and save entity
        InterviewFeedback feedback = new InterviewFeedback();
        feedback.setJob(job);
        feedback.setCandidate(candidate);
        feedback.setRoundName(request.getRoundName());
        feedback.setRoundNumber(request.getRoundNumber());
        feedback.setRoundType(request.getRoundType());
        feedback.setInterviewerName(request.getInterviewerName());
        feedback.setTranscript(request.getTranscript());

        // Candidate evaluation
        feedback.setCandidateScore(analysis.getCandidateScore());
        feedback.setCandidateRecommendation(analysis.getCandidateRecommendation());
        feedback.setTechnicalDepth(analysis.getTechnicalDepth());
        feedback.setCommunicationScore(analysis.getCommunicationScore());
        feedback.setProblemSolvingScore(analysis.getProblemSolvingScore());
        feedback.setCandidateStrengths(new HashSet<>(analysis.getCandidateStrengths()));
        feedback.setCandidateWeaknesses(new HashSet<>(analysis.getCandidateWeaknesses()));
        feedback.setCandidateSummary(analysis.getCandidateSummary());

        // Interviewer evaluation
        feedback.setInterviewerScore(analysis.getInterviewerScore());
        feedback.setInterviewerRating(analysis.getInterviewerRating());
        feedback.setQuestionQualityScore(analysis.getQuestionQualityScore());
        feedback.setQuestionRelevanceScore(analysis.getQuestionRelevanceScore());
        feedback.setBiasDetection(analysis.getBiasDetection());
        feedback.setInterviewerStrengths(new HashSet<>(analysis.getInterviewerStrengths()));
        feedback.setInterviewerImprovements(new HashSet<>(analysis.getInterviewerImprovements()));
        feedback.setInterviewerSummary(analysis.getInterviewerSummary());

        InterviewFeedback saved = feedbackRepository.save(feedback);
        feedbackCounter.increment();

        log.info("Interview analysis complete: id={} candidateScore={} interviewerScore={} recommendation={}",
                saved.getId(), analysis.getCandidateScore(),
                analysis.getInterviewerScore(), analysis.getCandidateRecommendation());

        return DtoMapper.toInterviewFeedbackResponse(saved);
    }

    /**
     * Get a specific feedback by ID.
     */
    @Transactional(readOnly = true)
    public InterviewFeedbackResponse getFeedbackById(Long id) {
        InterviewFeedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InterviewFeedback", "id", id));
        return DtoMapper.toInterviewFeedbackResponse(feedback);
    }

    /**
     * Get all interview feedback for a specific candidate across all jobs.
     */
    @Transactional(readOnly = true)
    public List<InterviewFeedbackResponse> getFeedbackByCandidate(Long candidateId) {
        if (!candidateRepository.existsById(candidateId)) {
            throw new ResourceNotFoundException("Candidate", "id", candidateId);
        }
        List<InterviewFeedbackResponse> responses = new ArrayList<>();
        for (InterviewFeedback f : feedbackRepository.findByCandidateIdOrderByCreatedAtDesc(candidateId)) {
            responses.add(DtoMapper.toInterviewFeedbackResponse(f));
        }
        return responses;
    }

    /**
     * Get all interview feedback for a specific job + candidate combination.
     * Shows the full interview journey across all rounds.
     */
    @Transactional(readOnly = true)
    public List<InterviewFeedbackResponse> getFeedbackByJobAndCandidate(Long jobId, Long candidateId) {
        jobService.findJobOrThrow(jobId);
        List<InterviewFeedbackResponse> responses = new ArrayList<>();
        for (InterviewFeedback f : feedbackRepository.findByJobIdAndCandidateIdOrderByRoundNumberAsc(jobId, candidateId)) {
            responses.add(DtoMapper.toInterviewFeedbackResponse(f));
        }
        return responses;
    }

    /**
     * Get all interview feedback for a job.
     */
    @Transactional(readOnly = true)
    public List<InterviewFeedbackResponse> getFeedbackByJob(Long jobId) {
        jobService.findJobOrThrow(jobId);
        List<InterviewFeedbackResponse> responses = new ArrayList<>();
        for (InterviewFeedback f : feedbackRepository.findByJobIdOrderByRoundNumberAsc(jobId)) {
            responses.add(DtoMapper.toInterviewFeedbackResponse(f));
        }
        return responses;
    }

    /**
     * Get interviewer performance report — average scores across all their interviews.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getInterviewerReport(String interviewerName) {
        List<InterviewFeedback> feedbacks = feedbackRepository.findByInterviewerName(interviewerName);
        if (feedbacks.isEmpty()) {
            throw new ResourceNotFoundException("InterviewFeedback", "interviewerName", interviewerName);
        }

        double avgScore = 0;
        double avgQuestionQuality = 0;
        double avgQuestionRelevance = 0;
        int biasNone = 0, biasMinor = 0, biasSignificant = 0;

        for (InterviewFeedback f : feedbacks) {
            if (f.getInterviewerScore() != null) avgScore += f.getInterviewerScore();
            if (f.getQuestionQualityScore() != null) avgQuestionQuality += f.getQuestionQualityScore();
            if (f.getQuestionRelevanceScore() != null) avgQuestionRelevance += f.getQuestionRelevanceScore();
            if ("None Detected".equals(f.getBiasDetection())) biasNone++;
            else if ("Minor Concerns".equals(f.getBiasDetection())) biasMinor++;
            else if ("Significant Concerns".equals(f.getBiasDetection())) biasSignificant++;
        }

        int count = feedbacks.size();

        Map<String, Object> report = new HashMap<>();
        report.put("interviewerName", interviewerName);
        report.put("totalInterviews", count);
        report.put("averageScore", Math.round(avgScore / count * 10.0) / 10.0);
        report.put("averageQuestionQuality", Math.round(avgQuestionQuality / count * 10.0) / 10.0);
        report.put("averageQuestionRelevance", Math.round(avgQuestionRelevance / count * 10.0) / 10.0);

        Map<String, Integer> biasBreakdown = new HashMap<>();
        biasBreakdown.put("noneDetected", biasNone);
        biasBreakdown.put("minorConcerns", biasMinor);
        biasBreakdown.put("significantConcerns", biasSignificant);
        report.put("biasBreakdown", biasBreakdown);

        // Collect all improvement suggestions across interviews
        List<String> allImprovements = new ArrayList<>();
        for (InterviewFeedback f : feedbacks) {
            allImprovements.addAll(f.getInterviewerImprovements());
        }
        report.put("allImprovementSuggestions", allImprovements);

        List<InterviewFeedbackResponse> recentFeedback = new ArrayList<>();
        int limit = Math.min(5, count);
        for (int i = 0; i < limit; i++) {
            recentFeedback.add(DtoMapper.toInterviewFeedbackResponse(feedbacks.get(i)));
        }
        report.put("recentInterviews", recentFeedback);

        return report;
    }
}
