package com.mindloop.campus.controller;

import com.mindloop.campus.dto.CreateDailyCheckRequest;
import com.mindloop.campus.dto.DailyCheckResponse;
import com.mindloop.campus.service.DailyCheckService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/daily-checks")
public class DailyCheckController {

    private final DailyCheckService dailyCheckService;

    public DailyCheckController(DailyCheckService dailyCheckService) {
        this.dailyCheckService = dailyCheckService;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<DailyCheckResponse> create(@Valid @RequestBody CreateDailyCheckRequest request,
                                                     Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dailyCheckService.create(request, authentication.getName()));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<DailyCheckResponse>> findMine(Authentication authentication) {
        return ResponseEntity.ok(dailyCheckService.findMine(authentication.getName()));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasRole('PROFESSIONAL')")
    public ResponseEntity<List<DailyCheckResponse>> findByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(dailyCheckService.findByStudent(studentId));
    }

    @GetMapping("/week/{studentId}")
    @PreAuthorize("hasRole('PROFESSIONAL')")
    public ResponseEntity<List<DailyCheckResponse>> findCurrentWeekByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(dailyCheckService.findCurrentWeekByStudent(studentId));
    }
}
