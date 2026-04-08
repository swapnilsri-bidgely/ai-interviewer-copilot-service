package com.resumematcher.repository;

import com.resumematcher.entity.InterviewFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.QueryHint;
import java.util.List;

import static org.hibernate.jpa.QueryHints.HINT_FETCH_SIZE;

@Repository
public interface InterviewFeedbackRepository extends JpaRepository<InterviewFeedback, Long> {

    /**
     * Paginated – avoids loading every row for a job into the heap.
     * EntityGraph prevents N+1 on lazily-loaded associations.
     */
    @EntityGraph(attributePaths = {"candidate", "job"})
    Page<InterviewFeedback> findByJobIdOrderByRoundNumberAsc(Long jobId, Pageable pageable);

    /**
     * Slice variant for infinite-scroll / cursor-based navigation (no COUNT query).
     */
    @EntityGraph(attributePaths = {"candidate", "job"})
    Slice<InterviewFeedback> findByCandidateIdOrderByCreatedAtDesc(Long candidateId, Pageable pageable);

    @EntityGraph(attributePaths = {"candidate", "job"})
    Page<InterviewFeedback> findByJobIdAndCandidateIdOrderByRoundNumberAsc(
            Long jobId, Long candidateId, Pageable pageable);

    /**
     * JOIN FETCH collapses N+1 selects for associations.
     * HINT_FETCH_SIZE streams rows from the DB driver rather than buffering all at once.
     * Pageable keeps memory bounded; ensure an index exists on interviewer_name in DDL.
     */
    @QueryHints(value = {
            @QueryHint(name = HINT_FETCH_SIZE, value = "50")
    })
    @Query("SELECT f FROM InterviewFeedback f "
            + "LEFT JOIN FETCH f.candidate "
            + "LEFT JOIN FETCH f.job "
            + "WHERE f.interviewerName = :name "
            + "ORDER BY f.createdAt DESC")
    Page<InterviewFeedback> findByInterviewerName(
            @Param("name") String interviewerName, Pageable pageable);

    /**
     * Kept as-is functionally; consider @Cacheable at the service layer for
     * high-frequency reads to avoid repeated aggregation queries.
     */
    @Query("SELECT AVG(f.interviewerScore) FROM InterviewFeedback f WHERE f.interviewerName = :name")
    Double getAverageInterviewerScore(@Param("name") String interviewerName);

    // -----------------------------------------------------------------------
    // Legacy unbounded overloads – retained for binary compatibility with
    // existing callers that have not yet been migrated to paged variants.
    // Mark @Deprecated so the compiler warns call sites to migrate.
    // -----------------------------------------------------------------------

    @Deprecated
    @EntityGraph(attributePaths = {"candidate", "job"})
    List<InterviewFeedback> findByJobIdOrderByRoundNumberAsc(Long jobId);

    @Deprecated
    @EntityGraph(attributePaths = {"candidate", "job"})
    List<InterviewFeedback> findByCandidateIdOrderByCreatedAtDesc(Long candidateId);

    @Deprecated
    @EntityGraph(attributePaths = {"candidate", "job"})
    List<InterviewFeedback> findByJobIdAndCandidateIdOrderByRoundNumberAsc(Long jobId, Long candidateId);
}
