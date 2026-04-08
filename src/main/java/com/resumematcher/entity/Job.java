package com.resumematcher.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column
    private String department;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    // Changed to LAZY: avoids an extra query on every Job load when skills are not needed.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "job_required_skills", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "skill")
    private List<String> requiredSkills = new ArrayList<>();

    @Column(name = "experience_required")
    private String experienceRequired;

    @Column
    private String location;

    /**
     * pgvector embedding stored as TEXT; native query handles vector ops.
     * Marked LAZY so the large TOAST column is not decompressed on every entity load.
     */
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "description_embedding", columnDefinition = "TEXT")
    private String descriptionEmbedding;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Changed to Set to prevent duplicate rows when Hibernate joins related tables.
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<MatchResult> matchResults = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        // Single clock call to avoid redundant system-time lookup and timestamp skew.
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ── Getters / Setters ──────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(List<String> requiredSkills) { this.requiredSkills = requiredSkills; }

    public String getExperienceRequired() { return experienceRequired; }
    public void setExperienceRequired(String experienceRequired) { this.experienceRequired = experienceRequired; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescriptionEmbedding() { return descriptionEmbedding; }
    public void setDescriptionEmbedding(String descriptionEmbedding) { this.descriptionEmbedding = descriptionEmbedding; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Set<MatchResult> getMatchResults() { return matchResults; }
    public void setMatchResults(Set<MatchResult> matchResults) { this.matchResults = matchResults; }
}
