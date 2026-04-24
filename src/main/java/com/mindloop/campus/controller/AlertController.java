package com.mindloop.campus.controller;

import com.mindloop.campus.dto.AlertResponse;
import com.mindloop.campus.dto.UpdateAlertStatusRequest;
import com.mindloop.campus.service.AlertService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('PROFESSIONAL','ADMIN')")
    public ResponseEntity<List<AlertResponse>> findAll() {
        return ResponseEntity.ok(alertService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSIONAL','ADMIN')")
    public ResponseEntity<AlertResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.findById(id));
    }

    @PatchMapping("/{id}/assign/{professionalId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AlertResponse> assignProfessional(@PathVariable Long id, @PathVariable Long professionalId) {
        return ResponseEntity.ok(alertService.assignProfessional(id, professionalId));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('PROFESSIONAL')")
    public ResponseEntity<AlertResponse> updateStatus(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateAlertStatusRequest request) {
        return ResponseEntity.ok(alertService.updateStatus(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        alertService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
