package com.resumematcher.repository;

import com.resumematcher.entity.InterviewFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.QueryHint;
import java.util.List;

import static org.hibernate.jpa.QueryHints.HINT_READONLY;

@Repository
public interface InterviewFeedbackRepository extends JpaRepository<InterviewFeedback, Long> {

    /**
     * Paginated: prevents unbounded result sets for large job histories.
     * Keeps ORDER BY via Pageable sort direction so callers control it.
     */
    Page<InterviewFeedback> findByJobId(Long jobId, Pageable pageable);

    /**
     * Paginated: prevents unbounded result sets for prolific candidates.
     */
    Page<InterviewFeedback> findByCandidateId(Long candidateId, Pageable pageable);

    /**
     * Paginated: intersection of job + candidate with caller-controlled page size.
     */
    Page<InterviewFeedback> findByJobIdAndCandidateId(Long jobId, Long candidateId, Pageable pageable);

    /**
     * JOIN FETCH eliminates N+1 lazy-load for associated entities.
     * Pageable keeps the result bounded.
     * HINT_READONLY skips dirty-checking in the persistence context.
     *
     * NOTE: The interviewerName column MUST have a database index for this
     * query to avoid a full-table scan (add via schema migration or
     * @Table(indexes=@Index(columnList="interviewer_name")) on the entity).
     */
    @QueryHints(@QueryHint(name = HINT_READONLY, value = "true"))
    @Query("SELECT f FROM InterviewFeedback f "
         + "LEFT JOIN FETCH f.job "
         + "LEFT JOIN FETCH f.candidate "
         + "WHERE f.interviewerName = :name "
         + "ORDER BY f.createdAt DESC")
    Page<InterviewFeedback> findByInterviewerName(
            @Param("name") String interviewerName,
            Pageable pageable);

    /**
     * Pure aggregate — mark read-only so the persistence context skips
     * change-tracking overhead entirely.
     */
    @QueryHints(@QueryHint(name = HINT_READONLY, value = "true"))
    @Query("SELECT AVG(f.interviewerScore) FROM InterviewFeedback f WHERE f.interviewerName = :name")
    Double getAverageInterviewerScore(@Param("name") String interviewerName);
}
