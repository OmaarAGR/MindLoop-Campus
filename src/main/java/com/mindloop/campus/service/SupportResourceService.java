package com.mindloop.campus.service;

import com.mindloop.campus.dto.CreateSupportResourceRequest;
import com.mindloop.campus.dto.SupportResourceResponse;
import com.mindloop.campus.entity.SupportResource;
import com.mindloop.campus.enums.RiskLevel;
import com.mindloop.campus.exception.ResourceNotFoundException;
import com.mindloop.campus.repository.SupportResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupportResourceService {

    private final SupportResourceRepository supportResourceRepository;

    public SupportResourceService(SupportResourceRepository supportResourceRepository) {
        this.supportResourceRepository = supportResourceRepository;
    }

    @Transactional
    public SupportResourceResponse create(CreateSupportResourceRequest request) {
        SupportResource resource = new SupportResource(
                request.title(),
                request.type(),
                request.description(),
                request.url(),
                request.riskLevel()
        );
        return toResponse(supportResourceRepository.save(resource));
    }

    @Transactional(readOnly = true)
    public List<SupportResourceResponse> findAll() {
        return supportResourceRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<SupportResourceResponse> findByRiskLevel(RiskLevel riskLevel) {
        return supportResourceRepository.findByRiskLevel(riskLevel).stream().map(this::toResponse).toList();
    }

    @Transactional
    public SupportResourceResponse update(Long id, CreateSupportResourceRequest request) {
        SupportResource resource = getResource(id);
        resource.setTitle(request.title());
        resource.setType(request.type());
        resource.setDescription(request.description());
        resource.setUrl(request.url());
        resource.setRiskLevel(request.riskLevel());
        return toResponse(resource);
    }

    @Transactional
    public void delete(Long id) {
        supportResourceRepository.delete(getResource(id));
    }

    private SupportResource getResource(Long id) {
        return supportResourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recurso no encontrado con id: " + id));
    }

    private SupportResourceResponse toResponse(SupportResource resource) {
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
