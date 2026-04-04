package com.resumematcher.repository;

import com.resumematcher.entity.MatchResult;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {

    /**
     * Returns a pageable, JOIN-FETCHed list of results for a job ordered by score descending.
     * JOIN FETCH prevents N+1 queries when Job/Candidate associations are accessed.
     * Pageable prevents unbounded result sets.
     */
    @Query("SELECT m FROM MatchResult m JOIN FETCH m.job JOIN FETCH m.candidate "
            + "WHERE m.job.id = :jobId ORDER BY m.matchScore DESC")
    List<MatchResult> findByJobIdOrderByMatchScoreDesc(@Param("jobId") Long jobId, Pageable pageable);

    /**
     * Returns all results for a candidate; pageable to avoid unbounded loads.
     */
    @Query("SELECT m FROM MatchResult m JOIN FETCH m.job JOIN FETCH m.candidate "
            + "WHERE m.candidate.id = :candidateId")
    List<MatchResult> findByCandidateId(@Param("candidateId") Long candidateId, Pageable pageable);

    Optional<MatchResult> findByJobIdAndCandidateId(Long jobId, Long candidateId);

    /**
     * Returns a Page (with total-count support) of all results sorted by score descending.
     * Replaces the previous unbounded List-returning variant.
     */
    @Query(value = "SELECT m FROM MatchResult m ORDER BY m.matchScore DESC",
           countQuery = "SELECT COUNT(m) FROM MatchResult m")
    Page<MatchResult> findAllByOrderByMatchScoreDesc(Pageable pageable);

    /**
     * Returns a Page of all results sorted by creation date descending.
     */
    @Query(value = "SELECT m FROM MatchResult m ORDER BY m.createdAt DESC",
           countQuery = "SELECT COUNT(m) FROM MatchResult m")
    Page<MatchResult> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Cached average match score to avoid a full-table scan on every call.
     * Cache should be invalidated whenever new MatchResult rows are persisted.
     */
    @Cacheable("avgMatchScore")
    @Query("SELECT AVG(m.matchScore) FROM MatchResult m")
    Double getAverageMatchScore();
}
