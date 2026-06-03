package com.resumematcher.repository;

import com.resumematcher.entity.Candidate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

import jakarta.persistence.QueryHint;
import java.util.Optional;

import static org.hibernate.jpa.HibernateHints.HINT_READONLY;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    // HINT_READONLY skips Hibernate dirty-checking and first-level cache snapshot
    // for this pure lookup, reducing heap pressure and flush-time CPU cost.
    @QueryHints(@QueryHint(name = HINT_READONLY, value = "true"))
    Optional<Candidate> findByEmail(String email);

    // Slice<T> fetches pageSize+1 rows to detect hasNext without a COUNT(*) query.
    // Explicit @Query replaces the derived-name sort, preventing conflicting ORDER BY
    // clauses when Pageable also carries sort directives.
    @Query("SELECT c FROM Candidate c ORDER BY c.createdAt DESC")
    Slice<Candidate> findAllOrderByCreatedAtDesc(Pageable pageable);
}
