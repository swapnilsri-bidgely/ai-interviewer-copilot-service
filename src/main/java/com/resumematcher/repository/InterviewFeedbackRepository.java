package com.resumematcher.repository;

import com.resumematcher.entity.InterviewFeedback;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.QueryHint;
import java.util.List;

@Repository
public interface InterviewFeedbackRepository extends JpaRepository<InterviewFeedback, Long> {

    // Paged variant — preferred for large result sets
    Page<InterviewFeedback> findByJobIdOrderByRoundNumberAsc(Long jobId, Pageable pageable);

    // Convenience unbounded overload retained for callers that truly need all rows
    // (e.g. export); fetch-size hint avoids loading everything into one JDBC batch
    @QueryHints(@QueryHint(name = org.hibernate.jpa.HibernateHints.HINT_FETCH_SIZE, value = "50"))
    List<InterviewFeedback> findByJobIdOrderByRoundNumberAsc(Long jobId);

    Page<InterviewFeedback> findByCandidateIdOrderByCreatedAtDesc(Long candidateId, Pageable pageable);

    @QueryHints(@QueryHint(name = org.hibernate.jpa.HibernateHints.HINT_FETCH_SIZE, value = "50"))
    List<InterviewFeedback> findByCandidateIdOrderByCreatedAtDesc(Long candidateId);

    Page<InterviewFeedback> findByJobIdAndCandidateIdOrderByRoundNumberAsc(Long jobId, Long candidateId, Pageable pageable);

    List<InterviewFeedback> findByJobIdAndCandidateIdOrderByRoundNumberAsc(Long jobId, Long candidateId);

    // interviewer_name should have a DB index: CREATE INDEX idx_if_interviewer_name ON interview_feedback(interviewer_name);
    @QueryHints(@QueryHint(name = org.hibernate.jpa.HibernateHints.HINT_FETCH_SIZE, value = "50"))
    @Query("SELECT f FROM InterviewFeedback f WHERE f.interviewerName = :name ORDER BY f.createdAt DESC")
    Page<InterviewFeedback> findByInterviewerName(@Param("name") String interviewerName, Pageable pageable);

    // Retained for backward compatibility
    @QueryHints(@QueryHint(name = org.hibernate.jpa.HibernateHints.HINT_FETCH_SIZE, value = "50"))
    @Query("SELECT f FROM InterviewFeedback f WHERE f.interviewerName = :name ORDER BY f.createdAt DESC")
    List<InterviewFeedback> findByInterviewerName(@Param("name") String interviewerName);

    // Cache the aggregate — interviewer averages change infrequently and are
    // expensive to recompute on every call (full or index scan + aggregate).
    // Requires a 'interviewerScores' cache region configured in your CacheManager.
    // Ensure interviewer_name is indexed for the aggregate scan.
    @Cacheable(value = "interviewerScores", key = "#interviewerName")
    @Query("SELECT AVG(f.interviewerScore) FROM InterviewFeedback f WHERE f.interviewerName = :name")
    Double getAverageInterviewerScore(@Param("name") String interviewerName);
}
