package com.mindloop.campus.service;

import com.mindloop.campus.enums.RiskLevel;

import java.math.BigDecimal;
import java.util.List;

public record RiskAnalysisResult(
        RiskLevel riskLevel,
        BigDecimal averageStress,
        BigDecimal averageMood,
        List<String> predominantFactors,
        String justification,
        String recommendations,
        String microActions,
        boolean shouldGenerateAlert
) {
}
