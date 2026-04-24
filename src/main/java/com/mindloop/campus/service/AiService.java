package com.mindloop.campus.service;

import com.mindloop.campus.dto.AiAnalysisResponse;
import com.mindloop.campus.dto.CreateDailyCheckRequest;
import com.mindloop.campus.entity.DailyCheck;
import com.mindloop.campus.exception.BadRequestException;
import com.mindloop.campus.exception.ResourceNotFoundException;
import com.mindloop.campus.repository.DailyCheckRepository;
import com.mindloop.campus.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AiService {

    private final RiskAnalysisService riskAnalysisService;
    private final DailyCheckRepository dailyCheckRepository;
    private final StudentRepository studentRepository;

    public AiService(RiskAnalysisService riskAnalysisService,
                     DailyCheckRepository dailyCheckRepository,
                     StudentRepository studentRepository) {
        this.riskAnalysisService = riskAnalysisService;
        this.dailyCheckRepository = dailyCheckRepository;
        this.studentRepository = studentRepository;
    }

    public AiAnalysisResponse analyzeDailyCheck(CreateDailyCheckRequest request) {
        return riskAnalysisService.analyzeDailyCheck(request);
    }

    public AiAnalysisResponse findRiskPatterns(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Estudiante no encontrado con id: " + studentId);
        }

        LocalDate today = LocalDate.now();
        LocalDateTime start = today.minusDays(6).atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();
        List<DailyCheck> checks = dailyCheckRepository.findByStudentIdAndCreatedAtBetweenOrderByCreatedAtDesc(studentId, start, end);

        if (checks.isEmpty()) {
            throw new BadRequestException("No hay registros recientes para analizar patrones emocionales");
        }

        RiskAnalysisResult result = riskAnalysisService.analyzeWeekly(checks);
        return new AiAnalysisResponse(
                result.riskLevel().name(),
                result.predominantFactors(),
                result.justification(),
                result.recommendations(),
                result.microActions(),
                result.shouldGenerateAlert()
        );
    }
}
