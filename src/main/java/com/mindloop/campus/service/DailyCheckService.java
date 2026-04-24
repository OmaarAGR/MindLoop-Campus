package com.mindloop.campus.service;

import com.mindloop.campus.dto.CreateDailyCheckRequest;
import com.mindloop.campus.dto.DailyCheckResponse;
import com.mindloop.campus.entity.DailyCheck;
import com.mindloop.campus.entity.Student;
import com.mindloop.campus.exception.ResourceNotFoundException;
import com.mindloop.campus.repository.DailyCheckRepository;
import com.mindloop.campus.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DailyCheckService {

    private final DailyCheckRepository dailyCheckRepository;
    private final StudentRepository studentRepository;
    private final RiskAnalysisService riskAnalysisService;

    public DailyCheckService(DailyCheckRepository dailyCheckRepository,
                             StudentRepository studentRepository,
                             RiskAnalysisService riskAnalysisService) {
        this.dailyCheckRepository = dailyCheckRepository;
        this.studentRepository = studentRepository;
        this.riskAnalysisService = riskAnalysisService;
    }

    @Transactional
    public DailyCheckResponse create(CreateDailyCheckRequest request, String email) {
        Student student = studentRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario autenticado no tiene perfil de estudiante"));

        DailyCheck check = new DailyCheck();
        check.setStudent(student);
        check.setMoodScore(request.moodScore());
        check.setStressLevel(request.stressLevel());
        check.setSleepQuality(request.sleepQuality());
        check.setEnergyLevel(request.energyLevel());
        check.setIsolationLevel(request.isolationLevel());
        check.setAcademicPressure(request.academicPressure());
        check.setFreeText(request.freeText());
        check.setRiskFactors(riskAnalysisService.detectRiskFactors(request));

        return toResponse(dailyCheckRepository.save(check));
    }

    @Transactional(readOnly = true)
    public List<DailyCheckResponse> findMine(String email) {
        Student student = studentRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario autenticado no tiene perfil de estudiante"));
        return dailyCheckRepository.findByStudentIdOrderByCreatedAtDesc(student.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DailyCheckResponse> findByStudent(Long studentId) {
        return dailyCheckRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DailyCheckResponse> findCurrentWeekByStudent(Long studentId) {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.minusDays(6).atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        return dailyCheckRepository.findByStudentIdAndCreatedAtBetweenOrderByCreatedAtDesc(studentId, start, end).stream()
                .map(this::toResponse)
                .toList();
    }

    private DailyCheckResponse toResponse(DailyCheck check) {
        return new DailyCheckResponse(
                check.getId(),
                check.getStudent().getId(),
                check.getMoodScore(),
                check.getStressLevel(),
                check.getSleepQuality(),
                check.getEnergyLevel(),
                check.getIsolationLevel(),
                check.getAcademicPressure(),
                check.getFreeText(),
                check.getCreatedAt(),
                check.getRiskFactors().stream().map(factor -> factor.getName()).sorted().toList()
        );
    }
}
