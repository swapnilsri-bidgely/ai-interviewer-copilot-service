package com.resumematcher.dto;

import java.util.List;

/**
 * Internal DTO representing the structured output from LLM analysis.
 * Parsed from JSON returned by the LLM.
 */
public class LLMAnalysisResult {

    private int matchScore;
    private List<String> matchingSkills;
    private List<String> missingSkills;
    private String experienceMatch;
    private String recommendation;
    private String summary;

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public List<String> getMatchingSkills() { return matchingSkills; }
    public void setMatchingSkills(List<String> matchingSkills) { this.matchingSkills = matchingSkills; }

    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }

    public String getExperienceMatch() { return experienceMatch; }
    public void setExperienceMatch(String experienceMatch) { this.experienceMatch = experienceMatch; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
