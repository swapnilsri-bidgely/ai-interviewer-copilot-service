package com.resumematcher.repository;

import com.resumematcher.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.QueryHint;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    /**
     * Returns all jobs for a department — use only when the result set is
     * known to be small (e.g. internal tooling).  Prefer the pageable overload
     * for user-facing endpoints.
     */
    List<Job> findByDepartment(String department);

    /**
     * Paginated overload — preferred for user-facing queries to avoid loading
     * the entire department result set into memory.
     */
    Page<Job> findByDepartment(String department, Pageable pageable);

    /**
     * Case-insensitive location search.
     * Using LOWER() consistently lets a functional index on LOWER(location)
     * be utilised by the database engine.
     * QueryHint READ_ONLY prevents unnecessary dirty-checking overhead in the
     * persistence context for these read queries.
     */
    @QueryHints(@QueryHint(name = org.hibernate.jpa.HibernateHints.HINT_READ_ONLY, value = "true"))
    @Query("SELECT j FROM Job j WHERE LOWER(j.location) = LOWER(:location)")
    List<Job> findByLocationIgnoreCase(@Param("location") String location);

    /**
     * Paginated, case-insensitive location search — preferred for user-facing
     * endpoints.
     */
    @QueryHints(@QueryHint(name = org.hibernate.jpa.HibernateHints.HINT_READ_ONLY, value = "true"))
    @Query(value = "SELECT j FROM Job j WHERE LOWER(j.location) = LOWER(:location)",
           countQuery = "SELECT COUNT(j) FROM Job j WHERE LOWER(j.location) = LOWER(:location)")
    Page<Job> findByLocationIgnoreCase(@Param("location") String location, Pageable pageable);
}
