package com.resumematcher.repository;

import com.resumematcher.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.QueryHint;
import java.util.List;

import static org.hibernate.jpa.QueryHints.HINT_FETCH_SIZE;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    /**
     * Returns a bounded page of jobs for the given department.
     * Use Pageable.unpaged() only when the full result set is known to be small.
     */
    @QueryHints(value = @QueryHint(name = HINT_FETCH_SIZE, value = "50"))
    @EntityGraph(attributePaths = {"requirements"}) // adjust to actual associations
    Page<Job> findByDepartment(String department, Pageable pageable);

    /**
     * Case-insensitive location search backed by a function-based index on LOWER(location).
     * NOTE: Ensure a DB index exists: CREATE INDEX idx_job_location_lower ON job (LOWER(location));
     */
    @Query("SELECT j FROM Job j WHERE LOWER(j.location) = LOWER(:location)")
    @QueryHints(value = @QueryHint(name = HINT_FETCH_SIZE, value = "50"))
    Page<Job> findByLocationIgnoreCase(@Param("location") String location, Pageable pageable);

    // ---------------------------------------------------------------------------
    // Legacy non-paginated variants kept for backward compatibility.
    // Prefer the paginated overloads above for any large data set.
    // ---------------------------------------------------------------------------

    List<Job> findByDepartment(String department);

    @Query("SELECT j FROM Job j WHERE LOWER(j.location) = LOWER(:location)")
    List<Job> findByLocationIgnoreCase(@Param("location") String location);
}
