package com.resumematcher.repository;

import com.resumematcher.entity.Candidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

import javax.persistence.QueryHint;
import java.util.Optional;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    /**
     * Looks up a candidate by email address.
     * Performance note: the 'email' column MUST have a unique index on the
     * database level (e.g. @Column(unique = true) on the entity) so that this
     * query resolves in O(log n) via an index seek rather than a full-table scan.
     */
    @QueryHints(@QueryHint(name = org.hibernate.annotations.QueryHints.PASS_DISTINCT_THROUGH, value = "false"))
    Optional<Candidate> findByEmail(String email);

    /**
     * Returns a paginated slice of candidates.
     *
     * Sorting is driven entirely by the supplied {@link Pageable} (e.g.
     * {@code PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"))}).
     * This avoids the dual ORDER BY that the derived-name variant
     * {@code findAllByOrderByCreatedAtDesc} would generate and guarantees
     * a single LIMIT/OFFSET query backed by an index on {@code created_at}.
     *
     * Use {@code Page<Candidate>} when you need the total element count;
     * switch to {@code Slice<Candidate>} if you only need has-next navigation
     * and want to skip the extra COUNT(*) query.
     */
    Page<Candidate> findAll(Pageable pageable);
}
