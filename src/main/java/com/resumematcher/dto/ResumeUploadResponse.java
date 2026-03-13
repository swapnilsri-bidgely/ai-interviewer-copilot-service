package com.resumematcher.dto;

public class ResumeUploadResponse {

    private Long candidateId;
    private Long jobId;
    private String status;
    private String message;

    public ResumeUploadResponse() {}

    public ResumeUploadResponse(Long candidateId, Long jobId, String status, String message) {
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.status = status;
        this.message = message;
    }

    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
