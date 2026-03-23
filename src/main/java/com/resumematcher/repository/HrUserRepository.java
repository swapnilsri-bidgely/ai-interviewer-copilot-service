package com.resumematcher.repository;

import com.resumematcher.entity.HrUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HrUserRepository extends JpaRepository<HrUser, Long> {

    Optional<HrUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
