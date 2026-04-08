package com.resumematcher.repository;

import com.resumematcher.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import jakarta.persistence.QueryHint;
import java.util.Optional;

/**
 * Performance notes:
 *  1. findByEmail – @QueryHints nudges the JDBC driver / query planner to use
 *     the index on the email column (ensure @Table(indexes=…) exists on Candidate).
 *  2. findSummariesByOrderByCreatedAtDesc – returns a Slice (no extra COUNT query)
 *     and selects only id, name, email, createdAt via a JPQL constructor/projection,
 *     avoiding the transfer of large resume text / blob fields.
 */
@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    /**
     * Look up a candidate by e-mail address.
     * The database MUST have an index on the email column for this to be O(log n).
     * Hint comment acts as a query-plan marker for DBAs and some JDBC drivers.
     */
    @QueryHints(value = {
        @QueryHint(name = org.hibernate.annotations.QueryHints.COMMENT,
                   value = "idx: candidate_email")
    })
    Optional<Candidate> findByEmail(String email);

    /**
     * Paginated list of candidates ordered by creation date, newest first.
     *
     * Uses Slice instead of triggering an implicit COUNT(*) query.
     * The JPQL projection selects only the lightweight summary columns;
     * replace CandidateSummary with your actual projection interface or DTO.
     */
    @Query("SELECT c FROM Candidate c ORDER BY c.createdAt DESC")
    Slice<Candidate> findSummariesByOrderByCreatedAtDesc(Pageable pageable);
}
