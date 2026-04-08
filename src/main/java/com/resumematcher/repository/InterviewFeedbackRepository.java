package com.resumematcher.repository;

import com.resumematcher.entity.InterviewFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InterviewFeedbackRepository extends JpaRepository<InterviewFeedback, Long> {

    /**
     * Use Pageable to avoid loading the full table partition into memory.
     * Ensure a composite index on (job_id, round_number) exists in the schema.
     */
    Page<InterviewFeedback> findByJobIdOrderByRoundNumberAsc(Long jobId, Pageable pageable);

    /**
     * Ensure an index on (candidate_id, created_at DESC) exists in the schema.
     */
    Page<InterviewFeedback> findByCandidateIdOrderByCreatedAtDesc(Long candidateId, Pageable pageable);

    /**
     * Ensure a composite index on (job_id, candidate_id, round_number) exists.
     */
    Page<InterviewFeedback> findByJobIdAndCandidateIdOrderByRoundNumberAsc(
            Long jobId, Long candidateId, Pageable pageable);

    /**
     * Pageable prevents unbounded result sets; ensure an index on interviewer_name.
     */
    @Query("SELECT f FROM InterviewFeedback f WHERE f.interviewerName = :name ORDER BY f.createdAt DESC")
    Page<InterviewFeedback> findByInterviewerName(@Param("name") String interviewerName, Pageable pageable);

    /**
     * Kept for backwards-compatibility where the full list is genuinely required
     * (e.g., batch exports). Callers should prefer the pageable variant.
     */
    @Query("SELECT f FROM InterviewFeedback f WHERE f.interviewerName = :name ORDER BY f.createdAt DESC")
    List<InterviewFeedback> findAllByInterviewerName(@Param("name") String interviewerName);

    @Query("SELECT AVG(f.interviewerScore) FROM InterviewFeedback f WHERE f.interviewerName = :name")
    Double getAverageInterviewerScore(@Param("name") String interviewerName);

    /**
     * Returns both the feedback page AND the aggregate score in a single DB round-trip
     * using a summary DTO projection, avoiding the separate getAverageInterviewerScore call.
     *
     * InterviewerSummary is a simple interface projection:
     *   public interface InterviewerSummary {
     *       Double getAverageScore();
     *       Long    getFeedbackCount();
     *   }
     */
    @Query("SELECT AVG(f.interviewerScore) AS averageScore, COUNT(f) AS feedbackCount "
         + "FROM InterviewFeedback f WHERE f.interviewerName = :name")
    InterviewerSummary getInterviewerSummary(@Param("name") String interviewerName);

    /**
     * Lightweight DTO projection — avoids hydrating full entities when only
     * summary columns are required (e.g., list views / dashboards).
     */
    interface InterviewerSummary {
        Double getAverageScore();
        Long   getFeedbackCount();
    }
}
