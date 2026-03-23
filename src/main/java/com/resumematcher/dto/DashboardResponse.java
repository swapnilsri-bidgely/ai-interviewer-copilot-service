package com.resumematcher.dto;

import java.time.LocalDateTime;
import java.util.List;

public class DashboardResponse {

    // ── Summary Cards ───────────────────────────────────────────────────

    private SummaryCards summary;

    // ── Top Matched Candidates ──────────────────────────────────────────

    private List<TopMatchedCandidate> topMatchedCandidates;

    // ── Recent Uploads ──────────────────────────────────────────────────

    private List<RecentUpload> recentUploads;

    // ── Recent Jobs ─────────────────────────────────────────────────────

    private List<RecentJob> recentJobs;

    // ── Interview Insights ───────────────────────────────────────────────

    private InterviewInsights interviewInsights;

    // ── Getters / Setters ───────────────────────────────────────────────

    public SummaryCards getSummary() { return summary; }
    public void setSummary(SummaryCards summary) { this.summary = summary; }

    public List<TopMatchedCandidate> getTopMatchedCandidates() { return topMatchedCandidates; }
    public void setTopMatchedCandidates(List<TopMatchedCandidate> topMatchedCandidates) { this.topMatchedCandidates = topMatchedCandidates; }

    public List<RecentUpload> getRecentUploads() { return recentUploads; }
    public void setRecentUploads(List<RecentUpload> recentUploads) { this.recentUploads = recentUploads; }

    public List<RecentJob> getRecentJobs() { return recentJobs; }
    public void setRecentJobs(List<RecentJob> recentJobs) { this.recentJobs = recentJobs; }

    public InterviewInsights getInterviewInsights() { return interviewInsights; }
    public void setInterviewInsights(InterviewInsights interviewInsights) { this.interviewInsights = interviewInsights; }

    // ═══════════════════════════════════════════════════════════════════
    // Inner DTOs
    // ═══════════════════════════════════════════════════════════════════

    public static class SummaryCards {
        private long totalJobs;
        private long totalCandidates;
        private long totalMatches;
        private long totalInterviews;
        private Double averageMatchScore;

        public long getTotalJobs() { return totalJobs; }
        public void setTotalJobs(long totalJobs) { this.totalJobs = totalJobs; }

        public long getTotalCandidates() { return totalCandidates; }
        public void setTotalCandidates(long totalCandidates) { this.totalCandidates = totalCandidates; }

        public long getTotalMatches() { return totalMatches; }
        public void setTotalMatches(long totalMatches) { this.totalMatches = totalMatches; }

        public long getTotalInterviews() { return totalInterviews; }
        public void setTotalInterviews(long totalInterviews) { this.totalInterviews = totalInterviews; }

        public Double getAverageMatchScore() { return averageMatchScore; }
        public void setAverageMatchScore(Double averageMatchScore) { this.averageMatchScore = averageMatchScore; }
    }

    public static class TopMatchedCandidate {
        private Long candidateId;
        private String candidateName;
        private String candidateEmail;
        private Long jobId;
        private String jobTitle;
        private Integer matchScore;
        private String recommendation;
        private LocalDateTime matchedAt;

        public Long getCandidateId() { return candidateId; }
        public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }

        public String getCandidateName() { return candidateName; }
        public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

        public String getCandidateEmail() { return candidateEmail; }
        public void setCandidateEmail(String candidateEmail) { this.candidateEmail = candidateEmail; }

        public Long getJobId() { return jobId; }
        public void setJobId(Long jobId) { this.jobId = jobId; }

        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

        public Integer getMatchScore() { return matchScore; }
        public void setMatchScore(Integer matchScore) { this.matchScore = matchScore; }

        public String getRecommendation() { return recommendation; }
        public void setRecommendation(String recommendation) { this.recommendation = recommendation; }

        public LocalDateTime getMatchedAt() { return matchedAt; }
        public void setMatchedAt(LocalDateTime matchedAt) { this.matchedAt = matchedAt; }
    }

    public static class RecentUpload {
        private Long candidateId;
        private String candidateName;
        private String candidateEmail;
        private String resumeFileName;
        private LocalDateTime uploadedAt;

        public Long getCandidateId() { return candidateId; }
        public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }

        public String getCandidateName() { return candidateName; }
        public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

        public String getCandidateEmail() { return candidateEmail; }
        public void setCandidateEmail(String candidateEmail) { this.candidateEmail = candidateEmail; }

        public String getResumeFileName() { return resumeFileName; }
        public void setResumeFileName(String resumeFileName) { this.resumeFileName = resumeFileName; }

        public LocalDateTime getUploadedAt() { return uploadedAt; }
        public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }
    }

    public static class RecentJob {
        private Long jobId;
        private String title;
        private String department;
        private String location;
        private long candidateCount;
        private LocalDateTime createdAt;

        public Long getJobId() { return jobId; }
        public void setJobId(Long jobId) { this.jobId = jobId; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }

        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }

        public long getCandidateCount() { return candidateCount; }
        public void setCandidateCount(long candidateCount) { this.candidateCount = candidateCount; }

        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    public static class InterviewInsights {
        private long totalInterviewsConducted;
        private Double avgCandidateScore;
        private Double avgInterviewerScore;
        private long totalInterviewers;
        private List<TopInterviewer> topInterviewers;
        private List<RecentInterview> recentInterviews;

        public long getTotalInterviewsConducted() { return totalInterviewsConducted; }
        public void setTotalInterviewsConducted(long totalInterviewsConducted) { this.totalInterviewsConducted = totalInterviewsConducted; }

        public Double getAvgCandidateScore() { return avgCandidateScore; }
        public void setAvgCandidateScore(Double avgCandidateScore) { this.avgCandidateScore = avgCandidateScore; }

        public Double getAvgInterviewerScore() { return avgInterviewerScore; }
        public void setAvgInterviewerScore(Double avgInterviewerScore) { this.avgInterviewerScore = avgInterviewerScore; }

        public long getTotalInterviewers() { return totalInterviewers; }
        public void setTotalInterviewers(long totalInterviewers) { this.totalInterviewers = totalInterviewers; }

        public List<TopInterviewer> getTopInterviewers() { return topInterviewers; }
        public void setTopInterviewers(List<TopInterviewer> topInterviewers) { this.topInterviewers = topInterviewers; }

        public List<RecentInterview> getRecentInterviews() { return recentInterviews; }
        public void setRecentInterviews(List<RecentInterview> recentInterviews) { this.recentInterviews = recentInterviews; }
    }

    public static class TopInterviewer {
        private String name;
        private String department;
        private String specialization;
        private long interviewCount;
        private Double avgScore;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }

        public String getSpecialization() { return specialization; }
        public void setSpecialization(String specialization) { this.specialization = specialization; }

        public long getInterviewCount() { return interviewCount; }
        public void setInterviewCount(long interviewCount) { this.interviewCount = interviewCount; }

        public Double getAvgScore() { return avgScore; }
        public void setAvgScore(Double avgScore) { this.avgScore = avgScore; }
    }

    public static class RecentInterview {
        private Long id;
        private String candidateName;
        private String jobTitle;
        private String roundName;
        private String interviewerName;
        private Integer candidateScore;
        private Integer interviewerScore;
        private LocalDateTime createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getCandidateName() { return candidateName; }
        public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

        public String getJobTitle() { return jobTitle; }
        public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

        public String getRoundName() { return roundName; }
        public void setRoundName(String roundName) { this.roundName = roundName; }

        public String getInterviewerName() { return interviewerName; }
        public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }

        public Integer getCandidateScore() { return candidateScore; }
        public void setCandidateScore(Integer candidateScore) { this.candidateScore = candidateScore; }

        public Integer getInterviewerScore() { return interviewerScore; }
        public void setInterviewerScore(Integer interviewerScore) { this.interviewerScore = interviewerScore; }

        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}
