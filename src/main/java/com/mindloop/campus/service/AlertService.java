package com.mindloop.campus.service;

import com.mindloop.campus.dto.AlertResponse;
import com.mindloop.campus.dto.UpdateAlertStatusRequest;
import com.mindloop.campus.entity.Alert;
import com.mindloop.campus.entity.Professional;
import com.mindloop.campus.exception.ResourceNotFoundException;
import com.mindloop.campus.repository.AlertRepository;
import com.mindloop.campus.repository.ProfessionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alertRepository;
    private final ProfessionalRepository professionalRepository;

    public AlertService(AlertRepository alertRepository, ProfessionalRepository professionalRepository) {
        this.alertRepository = alertRepository;
        this.professionalRepository = professionalRepository;
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> findAll() {
        return alertRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AlertResponse findById(Long id) {
        return toResponse(getAlert(id));
    }

    @Transactional
    public AlertResponse assignProfessional(Long alertId, Long professionalId) {
        Alert alert = getAlert(alertId);
        Professional professional = professionalRepository.findById(professionalId)
                .orElseThrow(() -> new ResourceNotFoundException("Profesional no encontrado con id: " + professionalId));
        alert.setProfessional(professional);
        return toResponse(alert);
    }

    @Transactional
    public AlertResponse updateStatus(Long id, UpdateAlertStatusRequest request) {
        Alert alert = getAlert(id);
        alert.setStatus(request.status());
        return toResponse(alert);
    }

    @Transactional
    public void delete(Long id) {
        Alert alert = getAlert(id);
        alertRepository.delete(alert);
    }

    private Alert getAlert(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta no encontrada con id: " + id));
    }

    private AlertResponse toResponse(Alert alert) {
        String professionalName = alert.getProfessional() == null ? null : alert.getProfessional().getUser().getFullName();
        Long professionalId = alert.getProfessional() == null ? null : alert.getProfessional().getId();

        return new AlertResponse(
                alert.getId(),
                alert.getWeeklySummary().getId(),
                alert.getWeeklySummary().getStudent().getId(),
                alert.getWeeklySummary().getStudent().getUser().getFullName(),
                professionalId,
                professionalName,
                alert.getPriority().name(),
                alert.getStatus().name(),
                alert.getReason(),
                alert.getCreatedAt()
        );
    }
}
