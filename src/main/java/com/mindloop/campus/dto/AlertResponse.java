package com.mindloop.campus.dto;

import java.time.LocalDateTime;

public record AlertResponse(
        Long id,
        Long weeklySummaryId,
        Long studentId,
        String studentName,
        Long professionalId,
        String professionalName,
        String priority,
        String status,
        String reason,
        LocalDateTime createdAt
) {
}
