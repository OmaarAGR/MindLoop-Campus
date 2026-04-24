package com.mindloop.campus.controller;

import com.mindloop.campus.dto.CreateInterventionRequest;
import com.mindloop.campus.dto.InterventionResponse;
import com.mindloop.campus.dto.UpdateInterventionRequest;
import com.mindloop.campus.service.InterventionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interventions")
public class InterventionController {

    private final InterventionService interventionService;

    public InterventionController(InterventionService interventionService) {
        this.interventionService = interventionService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PROFESSIONAL')")
    public ResponseEntity<InterventionResponse> create(@Valid @RequestBody CreateInterventionRequest request,
                                                       Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(interventionService.create(request, authentication.getName()));
    }

    @GetMapping("/alert/{alertId}")
    @PreAuthorize("hasRole('PROFESSIONAL')")
    public ResponseEntity<List<InterventionResponse>> findByAlert(@PathVariable Long alertId) {
        return ResponseEntity.ok(interventionService.findByAlert(alertId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROFESSIONAL')")
    public ResponseEntity<InterventionResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody UpdateInterventionRequest request) {
        return ResponseEntity.ok(interventionService.update(id, request));
    }
}
