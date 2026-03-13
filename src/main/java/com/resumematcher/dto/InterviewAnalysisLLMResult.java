package com.resumematcher.dto;

import java.util.List;

/**
 * Internal DTO representing the structured LLM output
 * for interview transcript analysis.
 */
public class InterviewAnalysisLLMResult {

    // ── Candidate evaluation ───────────────────────────────────────────
    private int candidateScore;
    private String candidateRecommendation;
    private String technicalDepth;
    private int communicationScore;
    private int problemSolvingScore;
    private List<String> candidateStrengths;
    private List<String> candidateWeaknesses;
    private String candidateSummary;

    // ── Interviewer evaluation ─────────────────────────────────────────
    private int interviewerScore;
    private String interviewerRating;
    private int questionQualityScore;
    private int questionRelevanceScore;
    private String biasDetection;
    private List<String> interviewerStrengths;
    private List<String> interviewerImprovements;
    private String interviewerSummary;

    // ── Getters / Setters ──────────────────────────────────────────────

    public int getCandidateScore() { return candidateScore; }
    public void setCandidateScore(int candidateScore) { this.candidateScore = candidateScore; }

    public String getCandidateRecommendation() { return candidateRecommendation; }
    public void setCandidateRecommendation(String candidateRecommendation) { this.candidateRecommendation = candidateRecommendation; }

    public String getTechnicalDepth() { return technicalDepth; }
    public void setTechnicalDepth(String technicalDepth) { this.technicalDepth = technicalDepth; }

    public int getCommunicationScore() { return communicationScore; }
    public void setCommunicationScore(int communicationScore) { this.communicationScore = communicationScore; }

    public int getProblemSolvingScore() { return problemSolvingScore; }
    public void setProblemSolvingScore(int problemSolvingScore) { this.problemSolvingScore = problemSolvingScore; }

    public List<String> getCandidateStrengths() { return candidateStrengths; }
    public void setCandidateStrengths(List<String> candidateStrengths) { this.candidateStrengths = candidateStrengths; }

    public List<String> getCandidateWeaknesses() { return candidateWeaknesses; }
    public void setCandidateWeaknesses(List<String> candidateWeaknesses) { this.candidateWeaknesses = candidateWeaknesses; }

    public String getCandidateSummary() { return candidateSummary; }
    public void setCandidateSummary(String candidateSummary) { this.candidateSummary = candidateSummary; }

    public int getInterviewerScore() { return interviewerScore; }
    public void setInterviewerScore(int interviewerScore) { this.interviewerScore = interviewerScore; }

    public String getInterviewerRating() { return interviewerRating; }
    public void setInterviewerRating(String interviewerRating) { this.interviewerRating = interviewerRating; }

    public int getQuestionQualityScore() { return questionQualityScore; }
    public void setQuestionQualityScore(int questionQualityScore) { this.questionQualityScore = questionQualityScore; }

    public int getQuestionRelevanceScore() { return questionRelevanceScore; }
    public void setQuestionRelevanceScore(int questionRelevanceScore) { this.questionRelevanceScore = questionRelevanceScore; }

    public String getBiasDetection() { return biasDetection; }
    public void setBiasDetection(String biasDetection) { this.biasDetection = biasDetection; }

    public List<String> getInterviewerStrengths() { return interviewerStrengths; }
    public void setInterviewerStrengths(List<String> interviewerStrengths) { this.interviewerStrengths = interviewerStrengths; }

    public List<String> getInterviewerImprovements() { return interviewerImprovements; }
    public void setInterviewerImprovements(List<String> interviewerImprovements) { this.interviewerImprovements = interviewerImprovements; }

    public String getInterviewerSummary() { return interviewerSummary; }
    public void setInterviewerSummary(String interviewerSummary) { this.interviewerSummary = interviewerSummary; }
}
