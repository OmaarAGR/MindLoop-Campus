package com.mindloop.campus.repository;

import com.mindloop.campus.entity.DailyCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface DailyCheckRepository extends JpaRepository<DailyCheck, Long> {
    List<DailyCheck> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<DailyCheck> findByStudentIdAndCreatedAtBetweenOrderByCreatedAtDesc(Long studentId, LocalDateTime start, LocalDateTime end);
}
