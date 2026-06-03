package com.resumematcher.repository;

import com.resumematcher.entity.MatchResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.QueryHint;
import java.util.List;
import java.util.Optional;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {

    // Pageable overload prevents unbounded heap load for high-candidate jobs.
    Page<MatchResult> findByJobIdOrderByMatchScoreDesc(Long jobId, Pageable pageable);

    // Fetch-join avoids N+1 when callers access m.getJob() / m.getCandidate().
    @Query("SELECT m FROM MatchResult m JOIN FETCH m.job JOIN FETCH m.candidate WHERE m.candidate.id = :candidateId ORDER BY m.matchScore DESC")
    Page<MatchResult> findByCandidateId(@Param("candidateId") Long candidateId, Pageable pageable);

    // Single fetch-join lookup — no follow-on lazy selects.
    @Query("SELECT m FROM MatchResult m JOIN FETCH m.job JOIN FETCH m.candidate WHERE m.job.id = :jobId AND m.candidate.id = :candidateId")
    Optional<MatchResult> findByJobIdAndCandidateId(@Param("jobId") Long jobId, @Param("candidateId") Long candidateId);

    // Aggregate with a cache hint so the persistence provider can use its query cache.
    @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
    @Query("SELECT AVG(m.matchScore) FROM MatchResult m")
    Double getAverageMatchScore();

    // Global lists use Page to enforce a caller-supplied limit.
    Page<MatchResult> findAllByOrderByMatchScoreDesc(Pageable pageable);

    Page<MatchResult> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
