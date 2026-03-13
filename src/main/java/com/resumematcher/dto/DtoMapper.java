package com.resumematcher.dto;

import com.resumematcher.entity.Candidate;
import com.resumematcher.entity.InterviewFeedback;
import com.resumematcher.entity.Job;
import com.resumematcher.entity.MatchResult;

/**
 * Centralized mapper between entities and DTOs.
 * Avoids pulling in MapStruct for a project targeting Java 8.
 */
public final class DtoMapper {

    private DtoMapper() {}

    // ── Job ────────────────────────────────────────────────────────────

    public static Job toEntity(JobRequest req) {
        Job job = new Job();
        job.setTitle(req.getTitle());
        job.setDepartment(req.getDepartment());
        job.setDescription(req.getDescription());
        job.setRequiredSkills(req.getRequiredSkills());
        job.setExperienceRequired(req.getExperienceRequired());
        job.setLocation(req.getLocation());
        return job;
    }

    public static void updateEntity(Job job, JobRequest req) {
        job.setTitle(req.getTitle());
        job.setDepartment(req.getDepartment());
        job.setDescription(req.getDescription());
        job.setRequiredSkills(req.getRequiredSkills());
        job.setExperienceRequired(req.getExperienceRequired());
        job.setLocation(req.getLocation());
    }

    public static JobResponse toJobResponse(Job job) {
        JobResponse resp = new JobResponse();
        resp.setId(job.getId());
        resp.setTitle(job.getTitle());
        resp.setDepartment(job.getDepartment());
        resp.setDescription(job.getDescription());
        resp.setRequiredSkills(job.getRequiredSkills());
        resp.setExperienceRequired(job.getExperienceRequired());
        resp.setLocation(job.getLocation());
        resp.setCreatedAt(job.getCreatedAt());
        resp.setUpdatedAt(job.getUpdatedAt());
        return resp;
    }

    // ── Candidate ──────────────────────────────────────────────────────

    public static CandidateResponse toCandidateResponse(Candidate c) {
        CandidateResponse resp = new CandidateResponse();
        resp.setId(c.getId());
        resp.setName(c.getName());
        resp.setEmail(c.getEmail());
        resp.setPhone(c.getPhone());
        resp.setResumeFileName(c.getResumeFileName());
        resp.setParsedSkills(c.getParsedSkills());
        resp.setParsedExperience(c.getParsedExperience());
        resp.setParsedEducation(c.getParsedEducation());
        resp.setCreatedAt(c.getCreatedAt());
        return resp;
    }

    // ── MatchResult ────────────────────────────────────────────────────

    public static MatchResultResponse toMatchResultResponse(MatchResult m) {
        MatchResultResponse resp = new MatchResultResponse();
        resp.setId(m.getId());
        resp.setCandidateId(m.getCandidate().getId());
        resp.setCandidateName(m.getCandidate().getName());
        resp.setJobId(m.getJob().getId());
        resp.setJobTitle(m.getJob().getTitle());
        resp.setMatchScore(m.getMatchScore());
        resp.setMatchingSkills(m.getMatchingSkills());
        resp.setMissingSkills(m.getMissingSkills());
        resp.setExperienceMatch(m.getExperienceMatch());
        resp.setRecommendation(m.getRecommendation());
        resp.setSummary(m.getLlmSummary());
        resp.setSimilarityScore(m.getSimilarityScore());
        resp.setCreatedAt(m.getCreatedAt());
        return resp;
    }

    // ── InterviewFeedback ────────────────────────────────────────────────

    public static InterviewFeedbackResponse toInterviewFeedbackResponse(InterviewFeedback f) {
        InterviewFeedbackResponse resp = new InterviewFeedbackResponse();
        resp.setId(f.getId());
        resp.setJobId(f.getJob().getId());
        resp.setJobTitle(f.getJob().getTitle());
        resp.setCandidateId(f.getCandidate().getId());
        resp.setCandidateName(f.getCandidate().getName());

        resp.setRoundName(f.getRoundName());
        resp.setRoundNumber(f.getRoundNumber());
        resp.setRoundType(f.getRoundType());
        resp.setInterviewerName(f.getInterviewerName());

        resp.setCandidateScore(f.getCandidateScore());
        resp.setCandidateRecommendation(f.getCandidateRecommendation());
        resp.setTechnicalDepth(f.getTechnicalDepth());
        resp.setCommunicationScore(f.getCommunicationScore());
        resp.setProblemSolvingScore(f.getProblemSolvingScore());
        resp.setCandidateStrengths(f.getCandidateStrengths());
        resp.setCandidateWeaknesses(f.getCandidateWeaknesses());
        resp.setCandidateSummary(f.getCandidateSummary());

        resp.setInterviewerScore(f.getInterviewerScore());
        resp.setInterviewerRating(f.getInterviewerRating());
        resp.setQuestionQualityScore(f.getQuestionQualityScore());
        resp.setQuestionRelevanceScore(f.getQuestionRelevanceScore());
        resp.setBiasDetection(f.getBiasDetection());
        resp.setInterviewerStrengths(f.getInterviewerStrengths());
        resp.setInterviewerImprovements(f.getInterviewerImprovements());
        resp.setInterviewerSummary(f.getInterviewerSummary());

        resp.setCreatedAt(f.getCreatedAt());
        return resp;
    }
}
