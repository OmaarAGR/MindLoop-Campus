package com.mindloop.campus.repository;

import com.mindloop.campus.entity.Professional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfessionalRepository extends JpaRepository<Professional, Long> {
    Optional<Professional> findByUserEmail(String email);
    Optional<Professional> findFirstByAvailableTrue();
}
