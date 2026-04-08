package com.resumematcher.entity;

import org.hibernate.annotations.BatchSize;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "candidates")
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Email
    @Column
    private String email;

    @Column
    private String phone;

    @Column(name = "resume_text", columnDefinition = "TEXT")
    private String resumeText;

    @Column(name = "resume_file_name")
    private String resumeFileName;

    /** Serialized embedding vector */
    @Column(name = "resume_embedding", columnDefinition = "TEXT")
    private String resumeEmbedding;

    /** Parsed structured skills from resume */
    // Changed from EAGER to LAZY: avoids loading the full skills collection on
    // every Candidate load when skills are not actually needed.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "candidate_skills",
            joinColumns = @JoinColumn(name = "candidate_id"),
            indexes = @Index(name = "idx_candidate_skills_candidate_id", columnList = "candidate_id")
    )
    @Column(name = "skill")
    private List<String> parsedSkills = new ArrayList<>();

    @Column(name = "parsed_experience", columnDefinition = "TEXT")
    private String parsedExperience;

    @Column(name = "parsed_education", columnDefinition = "TEXT")
    private String parsedEducation;

    @Column(name = "parsed_projects", columnDefinition = "TEXT")
    private String parsedProjects;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // @BatchSize prevents N+1 queries when loading matchResults for multiple
    // Candidate instances: Hibernate batches the secondary SELECTs instead of
    // issuing one per Candidate.
    @BatchSize(size = 25)
    @OneToMany(mappedBy = "candidate", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MatchResult> matchResults = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters / Setters ──────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getResumeText() { return resumeText; }
    public void setResumeText(String resumeText) { this.resumeText = resumeText; }

    public String getResumeFileName() { return resumeFileName; }
    public void setResumeFileName(String resumeFileName) { this.resumeFileName = resumeFileName; }

    public String getResumeEmbedding() { return resumeEmbedding; }
    public void setResumeEmbedding(String resumeEmbedding) { this.resumeEmbedding = resumeEmbedding; }

    public List<String> getParsedSkills() { return parsedSkills; }
    public void setParsedSkills(List<String> parsedSkills) { this.parsedSkills = parsedSkills; }

    public String getParsedExperience() { return parsedExperience; }
    public void setParsedExperience(String parsedExperience) { this.parsedExperience = parsedExperience; }

    public String getParsedEducation() { return parsedEducation; }
    public void setParsedEducation(String parsedEducation) { this.parsedEducation = parsedEducation; }

    public String getParsedProjects() { return parsedProjects; }
    public void setParsedProjects(String parsedProjects) { this.parsedProjects = parsedProjects; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<MatchResult> getMatchResults() { return matchResults; }
    public void setMatchResults(List<MatchResult> matchResults) { this.matchResults = matchResults; }
}
