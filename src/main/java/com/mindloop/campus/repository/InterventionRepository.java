package com.mindloop.campus.repository;

import com.mindloop.campus.entity.Intervention;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterventionRepository extends JpaRepository<Intervention, Long> {
    List<Intervention> findByAlertIdOrderByInterventionDateDesc(Long alertId);
}
