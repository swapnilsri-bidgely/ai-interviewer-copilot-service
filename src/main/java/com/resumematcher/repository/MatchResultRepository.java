package com.resumematcher.repository;

import com.resumematcher.entity.MatchResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {

    // JOIN FETCH prevents N+1 queries when job/candidate associations are accessed
    @Query("SELECT m FROM MatchResult m JOIN FETCH m.job j JOIN FETCH m.candidate c WHERE j.id = :jobId ORDER BY m.matchScore DESC")
    List<MatchResult> findByJobIdOrderByMatchScoreDesc(@Param("jobId") Long jobId);

    @Query("SELECT m FROM MatchResult m JOIN FETCH m.job j JOIN FETCH m.candidate c WHERE c.id = :candidateId")
    List<MatchResult> findByCandidateId(@Param("candidateId") Long candidateId);

    @Query("SELECT m FROM MatchResult m JOIN FETCH m.job j JOIN FETCH m.candidate c WHERE j.id = :jobId AND c.id = :candidateId")
    Optional<MatchResult> findByJobIdAndCandidateId(@Param("jobId") Long jobId, @Param("candidateId") Long candidateId);

    // Removed duplicate findTopMatchesByJobId — covered by findByJobIdOrderByMatchScoreDesc above

    // Return Slice to avoid unnecessary COUNT(*) on the full table; use Page if total count is required
    @Query(value = "SELECT m FROM MatchResult m JOIN FETCH m.job JOIN FETCH m.candidate ORDER BY m.matchScore DESC",
           countQuery = "SELECT COUNT(m) FROM MatchResult m")
    Slice<MatchResult> findAllByOrderByMatchScoreDesc(Pageable pageable);

    // Aggregate: callers should consider caching this at the service layer with @Cacheable
    @Query("SELECT AVG(m.matchScore) FROM MatchResult m")
    Double getAverageMatchScore();

    @Query(value = "SELECT m FROM MatchResult m JOIN FETCH m.job JOIN FETCH m.candidate ORDER BY m.createdAt DESC",
           countQuery = "SELECT COUNT(m) FROM MatchResult m")
    Slice<MatchResult> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
