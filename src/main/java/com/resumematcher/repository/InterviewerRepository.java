package com.resumematcher.repository;

import com.resumematcher.entity.Interviewer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewerRepository extends JpaRepository<Interviewer, Long> {

    Optional<Interviewer> findByEmail(String email);

    Optional<Interviewer> findByNameIgnoreCase(String name);

    List<Interviewer> findByActiveTrue();

    List<Interviewer> findByDepartment(String department);

    boolean existsByEmail(String email);
}
