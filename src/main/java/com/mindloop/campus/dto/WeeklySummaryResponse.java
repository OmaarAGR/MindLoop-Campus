package com.mindloop.campus.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record WeeklySummaryResponse(
        Long id,
        Long studentId,
        String studentName,
        LocalDate weekStart,
        LocalDate weekEnd,
        BigDecimal averageStress,
        BigDecimal averageMood,
        String riskLevel,
        String aiAnalysis,
        String actionPlan,
        List<SupportResourceResponse> supportResources
) {
}
