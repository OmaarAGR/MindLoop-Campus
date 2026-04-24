package com.mindloop.campus.dto;

import java.util.List;

public record AiAnalysisResponse(
        String riskLevel,
        List<String> predominantFactors,
        String justification,
        String recommendations,
        String microActions,
        boolean shouldGenerateAlert
) {
}
