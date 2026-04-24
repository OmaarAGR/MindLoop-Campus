package com.mindloop.campus.controller;

import com.mindloop.campus.dto.WeeklySummaryResponse;
import com.mindloop.campus.service.WeeklySummaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/weekly-summaries")
public class WeeklySummaryController {

    private final WeeklySummaryService weeklySummaryService;

    public WeeklySummaryController(WeeklySummaryService weeklySummaryService) {
        this.weeklySummaryService = weeklySummaryService;
    }

    @PostMapping("/generate/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSIONAL','ADMIN')")
    public ResponseEntity<WeeklySummaryResponse> generate(@PathVariable Long studentId) {
        return ResponseEntity.ok(weeklySummaryService.generate(studentId));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<WeeklySummaryResponse>> findMine(Authentication authentication) {
        return ResponseEntity.ok(weeklySummaryService.findMine(authentication.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT','PROFESSIONAL','ADMIN')")
    public ResponseEntity<WeeklySummaryResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(weeklySummaryService.findById(id));
    }

    @GetMapping("/risk/high")
    @PreAuthorize("hasRole('PROFESSIONAL')")
    public ResponseEntity<List<WeeklySummaryResponse>> findHighRisk() {
        return ResponseEntity.ok(weeklySummaryService.findHighRisk());
    }
}
