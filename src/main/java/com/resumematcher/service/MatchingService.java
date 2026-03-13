package com.resumematcher.service;

import com.resumematcher.dto.*;
import com.resumematcher.entity.Candidate;
import com.resumematcher.entity.Job;
import com.resumematcher.entity.MatchResult;
import com.resumematcher.exception.ResourceNotFoundException;
import com.resumematcher.llm.LLMService;
import com.resumematcher.rag.RetrievalService;
import com.resumematcher.repository.CandidateRepository;
import com.resumematcher.repository.MatchResultRepository;
import com.resumematcher.vector.VectorSearchService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Orchestrates the full resume matching pipeline:
 *   Upload → Parse → Embed → Retrieve JD Context → LLM Analyze → Store Result
 */
@Service
@Transactional
public class MatchingService {

    private static final Logger log = LoggerFactory.getLogger(MatchingService.class);

    private final JobService jobService;
    private final ResumeService resumeService;
    private final LLMService llmService;
    private final RetrievalService retrievalService;
    private final VectorSearchService vectorSearchService;
    private final MatchResultRepository matchResultRepository;
    private final CandidateRepository candidateRepository;
    private final Counter matchCounter;

    public MatchingService(JobService jobService,
                           ResumeService resumeService,
                           LLMService llmService,
                           RetrievalService retrievalService,
                           VectorSearchService vectorSearchService,
                           MatchResultRepository matchResultRepository,
                           CandidateRepository candidateRepository,
                           MeterRegistry registry) {
        this.jobService = jobService;
        this.resumeService = resumeService;
        this.llmService = llmService;
        this.retrievalService = retrievalService;
        this.vectorSearchService = vectorSearchService;
        this.matchResultRepository = matchResultRepository;
        this.candidateRepository = candidateRepository;
        this.matchCounter = Counter.builder("resume.matches.total")
                .description("Total resume match analyses performed")
                .register(registry);
    }

    /**
     * Synchronous pipeline: upload resume → match against job.
     * Returns the upload response immediately; analysis result stored in DB.
     */
    public MatchResultResponse uploadAndMatch(Long jobId, MultipartFile file) {
        log.info("Starting match pipeline for jobId={} file={}", jobId, file.getOriginalFilename());

        // 1. Validate job exists
        Job job = jobService.findJobOrThrow(jobId);

        // 2. Parse resume and create/update candidate
        Candidate candidate = resumeService.processResume(file);

        // 3. Compute embedding similarity
        double similarity = vectorSearchService.cosineSimilarity(
                job.getDescriptionEmbedding(), candidate.getResumeEmbedding());
        log.info("Cosine similarity between job {} and candidate {}: {}", jobId, candidate.getId(), similarity);

        // 4. Build RAG context from job
        String jobContext = retrievalService.buildJobContext(job);

        // 5. LLM analysis
        LLMAnalysisResult analysis = llmService.analyzeMatch(jobContext, candidate.getResumeText());

        // 6. Store match result
        MatchResult matchResult = matchResultRepository
                .findByJobIdAndCandidateId(jobId, candidate.getId())
                .orElse(new MatchResult());

        matchResult.setJob(job);
        matchResult.setCandidate(candidate);
        matchResult.setMatchScore(analysis.getMatchScore());
        matchResult.setMatchingSkills(new HashSet<>(analysis.getMatchingSkills()));
        matchResult.setMissingSkills(new HashSet<>(analysis.getMissingSkills()));
        matchResult.setExperienceMatch(analysis.getExperienceMatch());
        matchResult.setRecommendation(analysis.getRecommendation());
        matchResult.setLlmSummary(analysis.getSummary());
        matchResult.setSimilarityScore(similarity);

        MatchResult saved = matchResultRepository.save(matchResult);
        matchCounter.increment();

        log.info("Match complete: jobId={} candidateId={} score={} recommendation={}",
                jobId, candidate.getId(), analysis.getMatchScore(), analysis.getRecommendation());

        return DtoMapper.toMatchResultResponse(saved);
    }

    /**
     * Async version of the matching pipeline.
     * Returns a Future; the caller gets an immediate acknowledgment.
     */
    @Async("matchingTaskExecutor")
    public CompletableFuture<MatchResultResponse> uploadAndMatchAsync(Long jobId, MultipartFile file) {
        MatchResultResponse result = uploadAndMatch(jobId, file);
        return CompletableFuture.completedFuture(result);
    }

    /**
     * Get all candidates matched to a specific job, sorted by score.
     */
    @Transactional(readOnly = true)
    public List<MatchResultResponse> getCandidatesForJob(Long jobId) {
        jobService.findJobOrThrow(jobId); // validate
        List<MatchResultResponse> responses = new ArrayList<>();
        for (MatchResult m : matchResultRepository.findByJobIdOrderByMatchScoreDesc(jobId)) {
            responses.add(DtoMapper.toMatchResultResponse(m));
        }
        return responses;
    }

    /**
     * Get analysis results for a specific candidate.
     */
    @Transactional(readOnly = true)
    public List<MatchResultResponse> getAnalysisForCandidate(Long candidateId) {
        if (!candidateRepository.existsById(candidateId)) {
            throw new ResourceNotFoundException("Candidate", "id", candidateId);
        }
        List<MatchResultResponse> responses = new ArrayList<>();
        for (MatchResult m : matchResultRepository.findByCandidateId(candidateId)) {
            responses.add(DtoMapper.toMatchResultResponse(m));
        }
        return responses;
    }

    /**
     * Get top N matches for a job, sorted by match score descending.
     */
    @Transactional(readOnly = true)
    public List<MatchResultResponse> getTopMatches(Long jobId, int limit) {
        jobService.findJobOrThrow(jobId);
        List<MatchResult> all = matchResultRepository.findTopMatchesByJobId(jobId);
        List<MatchResultResponse> responses = new ArrayList<>();
        int count = 0;
        for (MatchResult m : all) {
            if (count >= limit) break;
            responses.add(DtoMapper.toMatchResultResponse(m));
            count++;
        }
        return responses;
    }
}
