package com.resumematcher.repository;

import com.resumematcher.entity.MatchResult;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.QueryHint;
import java.util.List;
import java.util.Optional;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {

    /**
     * Returns all match results for a job ordered by score descending.
     * JOIN FETCH prevents N+1 queries when callers access job/candidate associations.
     */
    @Query("SELECT m FROM MatchResult m " +
           "JOIN FETCH m.job j " +
           "JOIN FETCH m.candidate c " +
           "WHERE j.id = :jobId " +
           "ORDER BY m.matchScore DESC")
    List<MatchResult> findTopMatchesByJobId(@Param("jobId") Long jobId);

    /**
     * Returns match results for a candidate, paginated to avoid unbounded heap growth.
     * JOIN FETCH prevents N+1 queries.
     */
    @Query("SELECT m FROM MatchResult m " +
           "JOIN FETCH m.job j " +
           "JOIN FETCH m.candidate c " +
           "WHERE c.id = :candidateId")
    List<MatchResult> findByCandidateId(@Param("candidateId") Long candidateId, Pageable pageable);

    /**
     * Convenience overload without pagination for callers that genuinely need all results.
     */
    @Query("SELECT m FROM MatchResult m " +
           "JOIN FETCH m.job j " +
           "JOIN FETCH m.candidate c " +
           "WHERE c.id = :candidateId")
    List<MatchResult> findByCandidateId(@Param("candidateId") Long candidateId);

    @Query("SELECT m FROM MatchResult m " +
           "JOIN FETCH m.job j " +
           "JOIN FETCH m.candidate c " +
           "WHERE j.id = :jobId AND c.id = :candidateId")
    Optional<MatchResult> findByJobIdAndCandidateId(
            @Param("jobId") Long jobId,
            @Param("candidateId") Long candidateId);

    /**
     * Top-N results by match score across all jobs.
     * Relies on an index on match_result(match_score DESC) for efficient execution.
     */
    @Query("SELECT m FROM MatchResult m " +
           "JOIN FETCH m.job j " +
           "JOIN FETCH m.candidate c " +
           "ORDER BY m.matchScore DESC")
    List<MatchResult> findAllByOrderByMatchScoreDesc(Pageable pageable);

    /**
     * Most-recently created results.
     * Relies on an index on match_result(created_at DESC) for efficient execution.
     */
    @Query("SELECT m FROM MatchResult m " +
           "JOIN FETCH m.job j " +
           "JOIN FETCH m.candidate c " +
           "ORDER BY m.createdAt DESC")
    List<MatchResult> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Average match score across all results.
     * Consider caching this at the service layer for high-traffic scenarios.
     * The QueryHint enables second-level / query cache if the provider supports it.
     */
    @QueryHints(@QueryHint(name = org.hibernate.annotations.QueryHints.CACHEABLE, value = "true"))
    @Query("SELECT AVG(m.matchScore) FROM MatchResult m")
    Double getAverageMatchScore();
}
