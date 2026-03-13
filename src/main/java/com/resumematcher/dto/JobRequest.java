package com.resumematcher.dto;

import javax.validation.constraints.NotBlank;
import java.util.List;

public class JobRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String department;

    @NotBlank(message = "Description is required")
    private String description;

    private List<String> requiredSkills;

    private String experienceRequired;

    private String location;

    // ── Getters / Setters ──────────────────────────────────────────────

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
}
