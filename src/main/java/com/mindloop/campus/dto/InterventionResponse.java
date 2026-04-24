package com.mindloop.campus.dto;

import java.time.LocalDateTime;

public record InterventionResponse(
        Long id,
        Long alertId,
        Long professionalId,
        String professionalName,
        String description,
        String nextStep,
        LocalDateTime interventionDate
) {
}
