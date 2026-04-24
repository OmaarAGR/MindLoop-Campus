package com.mindloop.campus.repository;

import com.mindloop.campus.entity.RiskFactor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RiskFactorRepository extends JpaRepository<RiskFactor, Long> {
    Optional<RiskFactor> findByName(String name);
}
