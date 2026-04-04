package com.resumematcher.repository;

import com.resumematcher.entity.Candidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

import javax.persistence.QueryHint;
import java.util.Optional;

import static org.hibernate.jpa.QueryHints.HINT_READONLY;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    /**
     * Looks up a candidate by email address.
     * Requires a unique index on the `email` column in the database
     * (e.g. @Column(unique = true) on the entity) to avoid a full-table scan.
     * Read-only hint disables Hibernate dirty-checking for this result.
     */
    @QueryHints(@QueryHint(name = HINT_READONLY, value = "true"))
    Optional<Candidate> findByEmail(String email);

    /**
     * Returns a paginated, descending-by-createdAt slice of candidates.
     * Returning Page<Candidate> instead of List<Candidate> ensures that
     * the LIMIT/OFFSET and COUNT queries are executed at the database level,
     * preventing the full result set from being loaded into heap memory.
     * Read-only hint disables Hibernate dirty-checking for all returned entities.
     */
    @QueryHints(@QueryHint(name = HINT_READONLY, value = "true"))
    Page<Candidate> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
