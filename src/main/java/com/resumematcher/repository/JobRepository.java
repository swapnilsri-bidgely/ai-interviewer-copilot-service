package com.resumematcher.repository;

import com.resumematcher.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByDepartment(String department);

    List<Job> findByLocationIgnoreCase(String location);
}
