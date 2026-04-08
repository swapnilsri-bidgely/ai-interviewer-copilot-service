package com.resumematcher.repository;

import com.resumematcher.entity.Candidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

import javax.persistence.QueryHint;
import java.util.Optional;

import static org.hibernate.annotations.QueryHints.READ_ONLY;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    /**
     * Looks up a candidate by e-mail address.
     * Relies on a UNIQUE index on the email column (declare @Column(unique=true)
     * on Candidate.email) to avoid a full table scan.
     */
    @QueryHints(value = {
        @QueryHint(name = READ_ONLY, value = "true"),
        @QueryHint(name = org.hibernate.jpa.QueryHints.HINT_CACHEABLE, value = "false")
    })
    Optional<Candidate> findByEmail(String email);

    /**
     * Returns a page of candidates ordered by creation date descending.
     * Returning Page<Candidate> instead of List<Candidate> keeps the total-count
     * query available to callers and makes the pagination contract explicit.
     * An index on (created_at DESC) on the candidates table is strongly recommended.
     */
    @Query("SELECT c FROM Candidate c ORDER BY c.createdAt DESC")
    @QueryHints(value = {
        @QueryHint(name = READ_ONLY, value = "true")
    })
    Page<Candidate> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
