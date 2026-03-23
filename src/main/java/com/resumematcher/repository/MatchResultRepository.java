package com.resumematcher.repository;

import com.resumematcher.entity.MatchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {

    List<MatchResult> findByJobIdOrderByMatchScoreDesc(Long jobId);

    List<MatchResult> findByCandidateId(Long candidateId);

    Optional<MatchResult> findByJobIdAndCandidateId(Long jobId, Long candidateId);

    @Query("SELECT m FROM MatchResult m WHERE m.job.id = :jobId ORDER BY m.matchScore DESC")
    List<MatchResult> findTopMatchesByJobId(@Param("jobId") Long jobId);

    List<MatchResult> findAllByOrderByMatchScoreDesc(org.springframework.data.domain.Pageable pageable);

    @Query("SELECT AVG(m.matchScore) FROM MatchResult m")
    Double getAverageMatchScore();

    List<MatchResult> findAllByOrderByCreatedAtDesc(org.springframework.data.domain.Pageable pageable);
}
