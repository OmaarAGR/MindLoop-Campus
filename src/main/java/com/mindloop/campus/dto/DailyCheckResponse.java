package com.mindloop.campus.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DailyCheckResponse(
        Long id,
        Long studentId,
        Integer moodScore,
        Integer stressLevel,
        Integer sleepQuality,
        Integer energyLevel,
        Integer isolationLevel,
        Integer academicPressure,
        String freeText,
        LocalDateTime createdAt,
        List<String> riskFactors
) {
}
