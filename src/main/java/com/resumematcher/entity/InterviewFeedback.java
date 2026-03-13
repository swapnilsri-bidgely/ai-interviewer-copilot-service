package com.resumematcher.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "interview_feedback")
public class InterviewFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    // ── Interview round details ────────────────────────────────────────

    @Column(name = "round_name", nullable = false)
    private String roundName;

    @Column(name = "round_number")
    private Integer roundNumber;

    @Column(name = "round_type")
    private String roundType; // TECHNICAL, BEHAVIORAL, SYSTEM_DESIGN, HR, CULTURAL_FIT, etc.

    @Column(name = "interviewer_name")
    private String interviewerName;

    // ── Transcript ─────────────────────────────────────────────────────

    @Column(name = "transcript", nullable = false, columnDefinition = "TEXT")
    private String transcript;

    // ── LLM-generated candidate evaluation ─────────────────────────────

    @Column(name = "candidate_score")
    private Integer candidateScore; // 0-100

    @Column(name = "candidate_recommendation")
    private String candidateRecommendation; // Strong Hire, Hire, No Hire, Strong No Hire

    @Column(name = "technical_depth")
    private String technicalDepth; // Excellent, Good, Fair, Poor

    @Column(name = "communication_score")
    private Integer communicationScore; // 0-10

    @Column(name = "problem_solving_score")
    private Integer problemSolvingScore; // 0-10

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "feedback_strengths", joinColumns = @JoinColumn(name = "feedback_id"))
    @Column(name = "strength")
    private List<String> candidateStrengths = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "feedback_weaknesses", joinColumns = @JoinColumn(name = "feedback_id"))
    @Column(name = "weakness")
    private List<String> candidateWeaknesses = new ArrayList<>();

    @Column(name = "candidate_summary", columnDefinition = "TEXT")
    private String candidateSummary;

    // ── LLM-generated interviewer evaluation ───────────────────────────

    @Column(name = "interviewer_score")
    private Integer interviewerScore; // 0-100

    @Column(name = "interviewer_rating")
    private String interviewerRating; // Excellent, Good, Average, Below Average, Poor

    @Column(name = "question_quality_score")
    private Integer questionQualityScore; // 0-10

    @Column(name = "question_relevance_score")
    private Integer questionRelevanceScore; // 0-10

    @Column(name = "bias_detection")
    private String biasDetection; // None Detected, Minor Concerns, Significant Concerns

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "feedback_interviewer_strengths", joinColumns = @JoinColumn(name = "feedback_id"))
    @Column(name = "strength")
    private List<String> interviewerStrengths = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "feedback_interviewer_improvements", joinColumns = @JoinColumn(name = "feedback_id"))
    @Column(name = "improvement")
    private List<String> interviewerImprovements = new ArrayList<>();

    @Column(name = "interviewer_summary", columnDefinition = "TEXT")
    private String interviewerSummary;

    // ── Metadata ───────────────────────────────────────────────────────

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters / Setters ──────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }

    public Candidate getCandidate() { return candidate; }
    public void setCandidate(Candidate candidate) { this.candidate = candidate; }

    public String getRoundName() { return roundName; }
    public void setRoundName(String roundName) { this.roundName = roundName; }

    public Integer getRoundNumber() { return roundNumber; }
    public void setRoundNumber(Integer roundNumber) { this.roundNumber = roundNumber; }

    public String getRoundType() { return roundType; }
    public void setRoundType(String roundType) { this.roundType = roundType; }

    public String getInterviewerName() { return interviewerName; }
    public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }

    public String getTranscript() { return transcript; }
    public void setTranscript(String transcript) { this.transcript = transcript; }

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

    public List<String> getCandidateStrengths() { return candidateStrengths; }
    public void setCandidateStrengths(List<String> candidateStrengths) { this.candidateStrengths = candidateStrengths; }

    public List<String> getCandidateWeaknesses() { return candidateWeaknesses; }
    public void setCandidateWeaknesses(List<String> candidateWeaknesses) { this.candidateWeaknesses = candidateWeaknesses; }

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

    public List<String> getInterviewerStrengths() { return interviewerStrengths; }
    public void setInterviewerStrengths(List<String> interviewerStrengths) { this.interviewerStrengths = interviewerStrengths; }

    public List<String> getInterviewerImprovements() { return interviewerImprovements; }
    public void setInterviewerImprovements(List<String> interviewerImprovements) { this.interviewerImprovements = interviewerImprovements; }

    public String getInterviewerSummary() { return interviewerSummary; }
    public void setInterviewerSummary(String interviewerSummary) { this.interviewerSummary = interviewerSummary; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
