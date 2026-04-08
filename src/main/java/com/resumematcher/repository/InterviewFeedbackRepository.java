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
     * Fetch feedback for a job ordered by round number.
     * Uses JOIN FETCH to avoid N+1 on lazy associations (adjust entity names as needed).
     * Pageable prevents unbounded result sets.
     */
    @Query("SELECT f FROM InterviewFeedback f "
            + "LEFT JOIN FETCH f.candidate "
            + "LEFT JOIN FETCH f.job "
            + "WHERE f.job.id = :jobId "
            + "ORDER BY f.roundNumber ASC")
    Page<InterviewFeedback> findByJobIdOrderByRoundNumberAsc(
            @Param("jobId") Long jobId, Pageable pageable);

    /**
     * Fetch feedback for a candidate ordered by creation date.
     * JOIN FETCH prevents N+1 on lazy associations.
     * Pageable prevents unbounded result sets.
     */
    @Query("SELECT f FROM InterviewFeedback f "
            + "LEFT JOIN FETCH f.candidate "
            + "LEFT JOIN FETCH f.job "
            + "WHERE f.candidate.id = :candidateId "
            + "ORDER BY f.createdAt DESC")
    Page<InterviewFeedback> findByCandidateIdOrderByCreatedAtDesc(
            @Param("candidateId") Long candidateId, Pageable pageable);

    /**
     * Fetch feedback for a specific job+candidate combination.
     * JOIN FETCH prevents N+1 on lazy associations.
     * Pageable prevents unbounded result sets.
     */
    @Query("SELECT f FROM InterviewFeedback f "
            + "LEFT JOIN FETCH f.candidate "
            + "LEFT JOIN FETCH f.job "
            + "WHERE f.job.id = :jobId "
            + "AND f.candidate.id = :candidateId "
            + "ORDER BY f.roundNumber ASC")
    Page<InterviewFeedback> findByJobIdAndCandidateIdOrderByRoundNumberAsc(
            @Param("jobId") Long jobId,
            @Param("candidateId") Long candidateId,
            Pageable pageable);

    /**
     * Fetch feedback by interviewer name.
     * Requires a database index on interview_feedback(interviewer_name) for efficiency.
     * Pageable prevents unbounded result sets.
     *
     * Recommended migration:
     *   CREATE INDEX idx_interview_feedback_interviewer_name
     *       ON interview_feedback (interviewer_name);
     */
    @Query("SELECT f FROM InterviewFeedback f "
            + "WHERE f.interviewerName = :name "
            + "ORDER BY f.createdAt DESC")
    Page<InterviewFeedback> findByInterviewerName(
            @Param("name") String interviewerName, Pageable pageable);

    /**
     * Compute the average score for an interviewer.
     * Requires a database index on interview_feedback(interviewer_name) for efficiency.
     * Callers should cache this result (e.g., via Spring @Cacheable) to avoid
     * repeated full scans for the same interviewer name.
     *
     * Recommended migration:
     *   CREATE INDEX idx_interview_feedback_interviewer_name
     *       ON interview_feedback (interviewer_name);
     */
    @Query("SELECT AVG(f.interviewerScore) FROM InterviewFeedback f "
            + "WHERE f.interviewerName = :name")
    Double getAverageInterviewerScore(@Param("name") String interviewerName);
}
