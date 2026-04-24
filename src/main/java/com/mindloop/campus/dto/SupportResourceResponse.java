package com.mindloop.campus.dto;

public record SupportResourceResponse(
        Long id,
        String title,
        String type,
        String description,
        String url,
        String riskLevel
) {
}
