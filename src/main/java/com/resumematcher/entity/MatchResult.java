package com.resumematcher.entity;

import org.hibernate.annotations.BatchSize;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "match_results",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"job_id", "candidate_id"})
        },
        indexes = {
                @Index(name = "idx_match_results_job_id",       columnList = "job_id"),
                @Index(name = "idx_match_results_candidate_id", columnList = "candidate_id")
        }
)
public class MatchResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @Column(name = "match_score")
    private Integer matchScore;

    // Changed from EAGER to LAZY to avoid automatic N+1 selects on every
    // MatchResult load; @BatchSize reduces round-trips when the collection
    // IS accessed across multiple parent entities.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "match_matching_skills", joinColumns = @JoinColumn(name = "match_id"))
    @Column(name = "skill")
    @BatchSize(size = 25)
    private Set<String> matchingSkills = new HashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "match_missing_skills", joinColumns = @JoinColumn(name = "match_id"))
    @Column(name = "skill")
    @BatchSize(size = 25)
    private Set<String> missingSkills = new HashSet<>();

    @Column(name = "experience_match")
    private String experienceMatch;

    @Column
    private String recommendation;

    @Column(name = "llm_summary", columnDefinition = "TEXT")
    private String llmSummary;

    @Column(name = "similarity_score")
    private Double similarityScore;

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

    public Integer getMatchScore() { return matchScore; }
    public void setMatchScore(Integer matchScore) { this.matchScore = matchScore; }

    public Set<String> getMatchingSkills() { return matchingSkills; }
    public void setMatchingSkills(Set<String> matchingSkills) { this.matchingSkills = matchingSkills; }

    public Set<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(Set<String> missingSkills) { this.missingSkills = missingSkills; }

    public String getExperienceMatch() { return experienceMatch; }
    public void setExperienceMatch(String experienceMatch) { this.experienceMatch = experienceMatch; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    public String getLlmSummary() { return llmSummary; }
    public void setLlmSummary(String llmSummary) { this.llmSummary = llmSummary; }

    public Double getSimilarityScore() { return similarityScore; }
    public void setSimilarityScore(Double similarityScore) { this.similarityScore = similarityScore; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
