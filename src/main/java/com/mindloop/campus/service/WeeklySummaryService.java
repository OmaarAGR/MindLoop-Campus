package com.mindloop.campus.service;

import com.mindloop.campus.dto.SupportResourceResponse;
import com.mindloop.campus.dto.WeeklySummaryResponse;
import com.mindloop.campus.entity.*;
import com.mindloop.campus.enums.AlertPriority;
import com.mindloop.campus.enums.AlertStatus;
import com.mindloop.campus.enums.RiskLevel;
import com.mindloop.campus.exception.BadRequestException;
import com.mindloop.campus.exception.ResourceNotFoundException;
import com.mindloop.campus.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
public class WeeklySummaryService {

    private final WeeklySummaryRepository weeklySummaryRepository;
    private final DailyCheckRepository dailyCheckRepository;
    private final StudentRepository studentRepository;
    private final SupportResourceRepository supportResourceRepository;
    private final AlertRepository alertRepository;
    private final ProfessionalRepository professionalRepository;
    private final RiskAnalysisService riskAnalysisService;

    public WeeklySummaryService(WeeklySummaryRepository weeklySummaryRepository,
                                DailyCheckRepository dailyCheckRepository,
                                StudentRepository studentRepository,
                                SupportResourceRepository supportResourceRepository,
                                AlertRepository alertRepository,
                                ProfessionalRepository professionalRepository,
                                RiskAnalysisService riskAnalysisService) {
        this.weeklySummaryRepository = weeklySummaryRepository;
        this.dailyCheckRepository = dailyCheckRepository;
        this.studentRepository = studentRepository;
        this.supportResourceRepository = supportResourceRepository;
        this.alertRepository = alertRepository;
        this.professionalRepository = professionalRepository;
        this.riskAnalysisService = riskAnalysisService;
    }

    @Transactional
    public WeeklySummaryResponse generate(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Estudiante no encontrado con id: " + studentId));

        LocalDate today = LocalDate.now();
        LocalDateTime start = today.minusDays(6).atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        List<DailyCheck> checks = dailyCheckRepository.findByStudentIdAndCreatedAtBetweenOrderByCreatedAtDesc(studentId, start, end);
        if (checks.isEmpty()) {
            throw new BadRequestException("No hay chequeos diarios recientes para generar el resumen semanal");
        }

        RiskAnalysisResult analysis = riskAnalysisService.analyzeWeekly(checks);
        List<SupportResource> resources = supportResourceRepository.findByRiskLevel(analysis.riskLevel());

        LocalDate weekStart = checks.stream().map(c -> c.getCreatedAt().toLocalDate()).min(LocalDate::compareTo).orElse(today.minusDays(6));
        LocalDate weekEnd = checks.stream().map(c -> c.getCreatedAt().toLocalDate()).max(LocalDate::compareTo).orElse(today);

        WeeklySummary summary = new WeeklySummary();
        summary.setStudent(student);
        summary.setWeekStart(weekStart);
        summary.setWeekEnd(weekEnd);
        summary.setAverageStress(analysis.averageStress());
        summary.setAverageMood(analysis.averageMood());
        summary.setRiskLevel(analysis.riskLevel());
        summary.setAiAnalysis(analysis.justification() + " Factores predominantes: " + String.join(", ", analysis.predominantFactors()) + ".");
        summary.setActionPlan(analysis.microActions());
        summary.setSupportResources(new HashSet<>(resources));

        WeeklySummary savedSummary = weeklySummaryRepository.save(summary);

        if (analysis.shouldGenerateAlert()) {
            Alert alert = new Alert();
            alert.setWeeklySummary(savedSummary);
            alert.setProfessional(professionalRepository.findFirstByAvailableTrue().orElse(null));
            alert.setPriority(toPriority(analysis.riskLevel()));
            alert.setStatus(AlertStatus.PENDIENTE);
            alert.setReason("Resumen semanal clasificado con riesgo " + analysis.riskLevel().name()
                    + ". " + analysis.justification());
            alertRepository.save(alert);
        }

        return toResponse(savedSummary);
    }

    @Transactional(readOnly = true)
    public List<WeeklySummaryResponse> findMine(String email) {
        Student student = studentRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario autenticado no tiene perfil de estudiante"));
        return weeklySummaryRepository.findByStudentIdOrderByWeekEndDesc(student.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public WeeklySummaryResponse findById(Long id) {
        WeeklySummary summary = weeklySummaryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resumen semanal no encontrado con id: " + id));
        return toResponse(summary);
    }

    @Transactional(readOnly = true)
    public List<WeeklySummaryResponse> findHighRisk() {
        return weeklySummaryRepository.findByRiskLevelInOrderByWeekEndDesc(List.of(RiskLevel.ALTO, RiskLevel.CRITICO)).stream()
                .map(this::toResponse)
                .toList();
    }

    private AlertPriority toPriority(RiskLevel riskLevel) {
        return switch (riskLevel) {
            case BAJO -> AlertPriority.BAJA;
            case MEDIO -> AlertPriority.MEDIA;
            case ALTO -> AlertPriority.ALTA;
            case CRITICO -> AlertPriority.URGENTE;
        };
    }

    private WeeklySummaryResponse toResponse(WeeklySummary summary) {
        return new WeeklySummaryResponse(
                summary.getId(),
                summary.getStudent().getId(),
                summary.getStudent().getUser().getFullName(),
                summary.getWeekStart(),
                summary.getWeekEnd(),
                summary.getAverageStress(),
                summary.getAverageMood(),
                summary.getRiskLevel().name(),
                summary.getAiAnalysis(),
                summary.getActionPlan(),
                summary.getSupportResources().stream().map(this::toResourceResponse).toList()
        );
    }

    private SupportResourceResponse toResourceResponse(SupportResource resource) {
        return new SupportResourceResponse(
                resource.getId(),
                resource.getTitle(),
                resource.getType().name(),
                resource.getDescription(),
                resource.getUrl(),
                resource.getRiskLevel().name()
        );
    }
}
