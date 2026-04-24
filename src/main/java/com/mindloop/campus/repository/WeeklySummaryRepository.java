package com.mindloop.campus.repository;

import com.mindloop.campus.entity.WeeklySummary;
import com.mindloop.campus.enums.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface WeeklySummaryRepository extends JpaRepository<WeeklySummary, Long> {
    List<WeeklySummary> findByStudentIdOrderByWeekEndDesc(Long studentId);
    List<WeeklySummary> findByRiskLevelInOrderByWeekEndDesc(Collection<RiskLevel> riskLevels);
}
