package com.mindloop.campus.service;

import com.mindloop.campus.dto.CreateInterventionRequest;
import com.mindloop.campus.dto.InterventionResponse;
import com.mindloop.campus.dto.UpdateInterventionRequest;
import com.mindloop.campus.entity.Alert;
import com.mindloop.campus.entity.Intervention;
import com.mindloop.campus.entity.Professional;
import com.mindloop.campus.exception.ResourceNotFoundException;
import com.mindloop.campus.repository.AlertRepository;
import com.mindloop.campus.repository.InterventionRepository;
import com.mindloop.campus.repository.ProfessionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InterventionService {

    private final InterventionRepository interventionRepository;
    private final AlertRepository alertRepository;
    private final ProfessionalRepository professionalRepository;

    public InterventionService(InterventionRepository interventionRepository,
                               AlertRepository alertRepository,
                               ProfessionalRepository professionalRepository) {
        this.interventionRepository = interventionRepository;
        this.alertRepository = alertRepository;
        this.professionalRepository = professionalRepository;
    }

    @Transactional
    public InterventionResponse create(CreateInterventionRequest request, String professionalEmail) {
        Alert alert = alertRepository.findById(request.alertId())
                .orElseThrow(() -> new ResourceNotFoundException("Alerta no encontrada con id: " + request.alertId()));
        Professional professional = professionalRepository.findByUserEmail(professionalEmail)
                .orElseThrow(() -> new ResourceNotFoundException("El usuario autenticado no tiene perfil profesional"));

        Intervention intervention = new Intervention();
        intervention.setAlert(alert);
        intervention.setProfessional(professional);
        intervention.setDescription(request.description());
        intervention.setNextStep(request.nextStep());

        return toResponse(interventionRepository.save(intervention));
    }

    @Transactional(readOnly = true)
    public List<InterventionResponse> findByAlert(Long alertId) {
        return interventionRepository.findByAlertIdOrderByInterventionDateDesc(alertId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public InterventionResponse update(Long id, UpdateInterventionRequest request) {
        Intervention intervention = interventionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Intervención no encontrada con id: " + id));
        if (request.description() != null && !request.description().isBlank()) {
            intervention.setDescription(request.description());
        }
        if (request.nextStep() != null) {
            intervention.setNextStep(request.nextStep());
        }
        return toResponse(intervention);
    }

    private InterventionResponse toResponse(Intervention intervention) {
        return new InterventionResponse(
                intervention.getId(),
                intervention.getAlert().getId(),
                intervention.getProfessional().getId(),
                intervention.getProfessional().getUser().getFullName(),
                intervention.getDescription(),
                intervention.getNextStep(),
                intervention.getInterventionDate()
        );
    }
}
