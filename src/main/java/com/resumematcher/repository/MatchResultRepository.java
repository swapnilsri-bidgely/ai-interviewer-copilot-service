package com.resumematcher.repository;

import com.resumematcher.entity.MatchResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {

    /**
     * Returns a paginated, score-ordered list of match results for a job.
     * Always supply a Pageable to avoid loading the entire table into heap.
     * JOIN FETCH eliminates N+1 selects on job/candidate associations.
     */
    @Query("SELECT m FROM MatchResult m "
            + "JOIN FETCH m.job j "
            + "JOIN FETCH m.candidate c "
            + "WHERE j.id = :jobId "
            + "ORDER BY m.matchScore DESC")
    Slice<MatchResult> findByJobIdOrderByMatchScoreDesc(
            @Param("jobId") Long jobId, Pageable pageable);

    /**
     * Convenience method for callers that need the top-N results only.
     * Spring Data translates 'Top{N}' into a SQL LIMIT clause.
     */
    @EntityGraph(attributePaths = {"job", "candidate"})
    List<MatchResult> findTop50ByJobIdOrderByMatchScoreDesc(Long jobId);

    /**
     * Returns paginated match results for a candidate.
     * JOIN FETCH eliminates N+1 selects on the job association.
     */
    @Query("SELECT m FROM MatchResult m "
            + "JOIN FETCH m.job j "
            + "JOIN FETCH m.candidate c "
            + "WHERE c.id = :candidateId")
    Slice<MatchResult> findByCandidateId(
            @Param("candidateId") Long candidateId, Pageable pageable);

    @EntityGraph(attributePaths = {"job", "candidate"})
    Optional<MatchResult> findByJobIdAndCandidateId(Long jobId, Long candidateId);

    /**
     * Full-table aggregate — expensive; cache the result at the service layer
     * with @Cacheable rather than calling this method on every request.
     */
    @Query("SELECT AVG(m.matchScore) FROM MatchResult m")
    Double getAverageMatchScore();

    /**
     * Returns a page of all results ordered by score descending.
     * Page<T> makes the paginated contract explicit and prevents
     * accidental removal of the Pageable argument.
     */
    @EntityGraph(attributePaths = {"job", "candidate"})
    Page<MatchResult> findAllByOrderByMatchScoreDesc(Pageable pageable);

    /**
     * Returns a page of all results ordered by creation date descending.
     */
    @EntityGraph(attributePaths = {"job", "candidate"})
    Page<MatchResult> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
