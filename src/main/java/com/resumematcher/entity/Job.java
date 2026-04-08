package com.resumematcher.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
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

    // Changed to LAZY: avoids an extra SELECT every time a Job is loaded when
    // skills are not needed (previously EAGER caused over-fetching).
    // Added @Index on the FK column so the JOIN is index-assisted.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "job_required_skills",
            joinColumns = @JoinColumn(name = "job_id"),
            indexes = @Index(name = "idx_job_required_skills_job_id", columnList = "job_id")
    )
    @Column(name = "skill")
    private List<String> requiredSkills = new ArrayList<>();

    @Column(name = "experience_required")
    private String experienceRequired;

    @Column
    private String location;

    /**
     * pgvector embedding stored as a binary (bytea) blob to avoid repeated
     * string serialisation/deserialisation overhead on every read/write.
     * Switch to the pgvector native type if the driver supports it.
     */
    @Lob
    @Column(name = "description_embedding")
    private byte[] descriptionEmbedding;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Changed from List to Set: avoids O(n) duplicate/element scans during
    // cascade and orphan-removal operations; LinkedHashSet preserves insertion order.
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<MatchResult> matchResults = new LinkedHashSet<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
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

    public byte[] getDescriptionEmbedding() { return descriptionEmbedding; }
    public void setDescriptionEmbedding(byte[] descriptionEmbedding) { this.descriptionEmbedding = descriptionEmbedding; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Set<MatchResult> getMatchResults() { return matchResults; }
    public void setMatchResults(Set<MatchResult> matchResults) { this.matchResults = matchResults; }
}
