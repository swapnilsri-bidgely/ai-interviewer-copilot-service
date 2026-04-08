package com.resumematcher.repository;

import com.resumematcher.entity.Job;
import org.hibernate.annotations.QueryHints;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.stereotype.Repository;

import javax.persistence.QueryHint;
import java.util.stream.Stream;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    /**
     * Paginated lookup by department.
     * Callers that need all results can pass Pageable.unpaged() but are
     * encouraged to supply an explicit page size to bound memory usage.
     */
    @org.springframework.data.jpa.repository.QueryHints({
        @QueryHint(name = QueryHints.READ_ONLY, value = "true")
    })
    Page<Job> findByDepartment(String department, Pageable pageable);

    /**
     * Case-insensitive location lookup backed by a LOWER() function index
     * (CREATE INDEX idx_job_location_lower ON job (LOWER(location))).
     * Using an explicit @Query with LOWER avoids double-wrapping by Spring Data
     * and makes the intent visible to the query planner.
     */
    @Query("SELECT j FROM Job j WHERE LOWER(j.location) = LOWER(:location)")
    @org.springframework.data.jpa.repository.QueryHints({
        @QueryHint(name = QueryHints.READ_ONLY, value = "true")
    })
    Page<Job> findByLocationIgnoreCase(String location, Pageable pageable);

    /**
     * Stream variant for bulk processing (e.g. export, indexing).
     * Must be used inside a @Transactional method and closed after use
     * to release the underlying JDBC cursor promptly.
     */
    @Query("SELECT j FROM Job j WHERE j.department = :department")
    @org.springframework.data.jpa.repository.QueryHints({
        @QueryHint(name = QueryHints.READ_ONLY, value = "true"),
        @QueryHint(name = QueryHints.FETCH_SIZE, value = "100")
    })
    Stream<Job> streamByDepartment(String department);
}
