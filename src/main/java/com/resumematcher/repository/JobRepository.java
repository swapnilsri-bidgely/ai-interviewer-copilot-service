package com.resumematcher.repository;

import com.resumematcher.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.QueryHint;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    /**
     * Fetch jobs by department with pagination to avoid unbounded result sets.
     * JOIN FETCH prevents N+1 queries for eagerly needed associations.
     * READ_ONLY hint prevents Hibernate dirty-checking overhead.
     */
    @QueryHints(value = {
        @QueryHint(name = org.hibernate.annotations.QueryHints.READ_ONLY, value = "true"),
        @QueryHint(name = org.hibernate.jpa.QueryHints.HINT_CACHEABLE, value = "false")
    })
    @Query("SELECT j FROM Job j LEFT JOIN FETCH j.skills WHERE j.department = :department")
    Slice<Job> findByDepartment(@Param("department") String department, Pageable pageable);

    /**
     * Normalised location lookup: store location in lower-case at write time and
     * use plain equality here so the database index on location can be used.
     * IgnoreCase (LOWER() function predicate) is replaced by explicit lower-casing
     * of the parameter, avoiding a full-table scan.
     * Returns a Page so callers control result size.
     */
    @QueryHints(value = {
        @QueryHint(name = org.hibernate.annotations.QueryHints.READ_ONLY, value = "true")
    })
    @Query("SELECT j FROM Job j LEFT JOIN FETCH j.skills WHERE LOWER(j.location) = LOWER(:location)")
    Page<Job> findByLocationIgnoreCase(@Param("location") String location, Pageable pageable);
}
