package com.mindloop.campus.repository;

import com.mindloop.campus.entity.SupportResource;
import com.mindloop.campus.enums.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportResourceRepository extends JpaRepository<SupportResource, Long> {
    List<SupportResource> findByRiskLevel(RiskLevel riskLevel);
}
