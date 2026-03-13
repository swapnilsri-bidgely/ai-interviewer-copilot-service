package com.resumematcher.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class InterviewFeedbackRequest {

    @NotNull(message = "Job ID is required")
    private Long jobId;

    @NotNull(message = "Candidate ID is required")
    private Long candidateId;

    @NotBlank(message = "Transcript is required")
    private String transcript;

    @NotBlank(message = "Round name is required")
    private String roundName; // e.g. "Technical Round 1", "HR Screening"

    private Integer roundNumber;

    private String roundType; // TECHNICAL, BEHAVIORAL, SYSTEM_DESIGN, HR, CULTURAL_FIT

    private String interviewerName;

    // ── Getters / Setters ──────────────────────────────────────────────

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }

    public String getTranscript() { return transcript; }
    public void setTranscript(String transcript) { this.transcript = transcript; }

    public String getRoundName() { return roundName; }
    public void setRoundName(String roundName) { this.roundName = roundName; }

    public Integer getRoundNumber() { return roundNumber; }
    public void setRoundNumber(Integer roundNumber) { this.roundNumber = roundNumber; }

    public String getRoundType() { return roundType; }
    public void setRoundType(String roundType) { this.roundType = roundType; }

    public String getInterviewerName() { return interviewerName; }
    public void setInterviewerName(String interviewerName) { this.interviewerName = interviewerName; }
}
