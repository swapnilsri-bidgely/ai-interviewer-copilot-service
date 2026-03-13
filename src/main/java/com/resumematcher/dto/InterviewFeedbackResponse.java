package com.resumematcher.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class InterviewFeedbackResponse {

    private Long id;
    private Long jobId;
    private String jobTitle;
    private Long candidateId;
    private String candidateName;

    // ── Round info ─────────────────────────────────────────────────────
    private String roundName;
    private Integer roundNumber;
    private String roundType;
    private String interviewerName;

    // ── Candidate evaluation ───────────────────────────────────────────
    private Integer candidateScore;
    private String candidateRecommendation;
    private String technicalDepth;
    private Integer communicationScore;
    private Integer problemSolvingScore;
    private Set<String> candidateStrengths;
    private Set<String> candidateWeaknesses;
    private String candidateSummary;

    // ── Interviewer evaluation ─────────────────────────────────────────
    private Integer interviewerScore;
    private String interviewerRating;
    private Integer questionQualityScore;
    private Integer questionRelevanceScore;
    private String biasDetection;
    private Set<String> interviewerStrengths;
    private Set<String> interviewerImprovements;
    private String interviewerSummary;

    private LocalDateTime createdAt;

    // ── Getters / Setters ──────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }

    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public String getRoundName() { return roundName; }
    public void setRoundName(String roundName) { this.roundName = roundName; }

    public Integer getRoundNumber() { return roundNumber; }
    public void setRoundNumber(Integer roundNumber) { this.roundNumber = roundNumber; }

    public String getRoundType() { return roundType; }
    public void setRoundType(String roundType) { this.roundType = roundType; }

    public String getInterviewerName() { return interviewerName; }
    public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }

    public Integer getCandidateScore() { return candidateScore; }
    public void setCandidateScore(Integer candidateScore) { this.candidateScore = candidateScore; }

    public String getCandidateRecommendation() { return candidateRecommendation; }
    public void setCandidateRecommendation(String candidateRecommendation) { this.candidateRecommendation = candidateRecommendation; }

    public String getTechnicalDepth() { return technicalDepth; }
    public void setTechnicalDepth(String technicalDepth) { this.technicalDepth = technicalDepth; }

    public Integer getCommunicationScore() { return communicationScore; }
    public void setCommunicationScore(Integer communicationScore) { this.communicationScore = communicationScore; }

    public Integer getProblemSolvingScore() { return problemSolvingScore; }
    public void setProblemSolvingScore(Integer problemSolvingScore) { this.problemSolvingScore = problemSolvingScore; }

    public Set<String> getCandidateStrengths() { return candidateStrengths; }
    public void setCandidateStrengths(Set<String> candidateStrengths) { this.candidateStrengths = candidateStrengths; }

    public Set<String> getCandidateWeaknesses() { return candidateWeaknesses; }
    public void setCandidateWeaknesses(Set<String> candidateWeaknesses) { this.candidateWeaknesses = candidateWeaknesses; }

    public String getCandidateSummary() { return candidateSummary; }
    public void setCandidateSummary(String candidateSummary) { this.candidateSummary = candidateSummary; }

    public Integer getInterviewerScore() { return interviewerScore; }
    public void setInterviewerScore(Integer interviewerScore) { this.interviewerScore = interviewerScore; }

    public String getInterviewerRating() { return interviewerRating; }
    public void setInterviewerRating(String interviewerRating) { this.interviewerRating = interviewerRating; }

    public Integer getQuestionQualityScore() { return questionQualityScore; }
    public void setQuestionQualityScore(Integer questionQualityScore) { this.questionQualityScore = questionQualityScore; }

    public Integer getQuestionRelevanceScore() { return questionRelevanceScore; }
    public void setQuestionRelevanceScore(Integer questionRelevanceScore) { this.questionRelevanceScore = questionRelevanceScore; }

    public String getBiasDetection() { return biasDetection; }
    public void setBiasDetection(String biasDetection) { this.biasDetection = biasDetection; }

    public Set<String> getInterviewerStrengths() { return interviewerStrengths; }
    public void setInterviewerStrengths(Set<String> interviewerStrengths) { this.interviewerStrengths = interviewerStrengths; }

    public Set<String> getInterviewerImprovements() { return interviewerImprovements; }
    public void setInterviewerImprovements(Set<String> interviewerImprovements) { this.interviewerImprovements = interviewerImprovements; }

    public String getInterviewerSummary() { return interviewerSummary; }
    public void setInterviewerSummary(String interviewerSummary) { this.interviewerSummary = interviewerSummary; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
