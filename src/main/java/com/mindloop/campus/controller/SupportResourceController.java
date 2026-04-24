package com.mindloop.campus.controller;

import com.mindloop.campus.dto.CreateSupportResourceRequest;
import com.mindloop.campus.dto.SupportResourceResponse;
import com.mindloop.campus.enums.RiskLevel;
import com.mindloop.campus.service.SupportResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/resources")
public class SupportResourceController {

    private final SupportResourceService supportResourceService;

    public SupportResourceController(SupportResourceService supportResourceService) {
        this.supportResourceService = supportResourceService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupportResourceResponse> create(@Valid @RequestBody CreateSupportResourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(supportResourceService.create(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT','PROFESSIONAL','ADMIN')")
    public ResponseEntity<List<SupportResourceResponse>> findAll() {
        return ResponseEntity.ok(supportResourceService.findAll());
    }

    @GetMapping("/risk/{riskLevel}")
    @PreAuthorize("hasAnyRole('STUDENT','PROFESSIONAL','ADMIN')")
    public ResponseEntity<List<SupportResourceResponse>> findByRiskLevel(@PathVariable RiskLevel riskLevel) {
        return ResponseEntity.ok(supportResourceService.findByRiskLevel(riskLevel));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupportResourceResponse> update(@PathVariable Long id,
                                                          @Valid @RequestBody CreateSupportResourceRequest request) {
        return ResponseEntity.ok(supportResourceService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        supportResourceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
