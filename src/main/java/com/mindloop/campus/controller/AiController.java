package com.mindloop.campus.controller;

import com.mindloop.campus.dto.AiAnalysisResponse;
import com.mindloop.campus.dto.CreateDailyCheckRequest;
import com.mindloop.campus.dto.WeeklySummaryResponse;
import com.mindloop.campus.service.AiService;
import com.mindloop.campus.service.WeeklySummaryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;
    private final WeeklySummaryService weeklySummaryService;

    public AiController(AiService aiService, WeeklySummaryService weeklySummaryService) {
        this.aiService = aiService;
        this.weeklySummaryService = weeklySummaryService;
    }

    @PostMapping("/analyze-daily-check")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<AiAnalysisResponse> analyzeDailyCheck(@Valid @RequestBody CreateDailyCheckRequest request) {
        return ResponseEntity.ok(aiService.analyzeDailyCheck(request));
    }

    @PostMapping("/generate-weekly-plan/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSIONAL','ADMIN')")
    public ResponseEntity<WeeklySummaryResponse> generateWeeklyPlan(@PathVariable Long studentId) {
        return ResponseEntity.ok(weeklySummaryService.generate(studentId));
    }

    @GetMapping("/risk-patterns/{studentId}")
    @PreAuthorize("hasRole('PROFESSIONAL')")
    public ResponseEntity<AiAnalysisResponse> latestRiskPattern(@PathVariable Long studentId) {
        return ResponseEntity.ok(aiService.findRiskPatterns(studentId));
    }
}
