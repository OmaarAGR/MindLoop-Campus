package com.mindloop.campus.dto;

import com.mindloop.campus.enums.ResourceType;
import com.mindloop.campus.enums.RiskLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSupportResourceRequest(
        @NotBlank @Size(max = 160) String title,
        @NotNull ResourceType type,
        @Size(max = 2000) String description,
        @Size(max = 500) String url,
        @NotNull RiskLevel riskLevel
) {
}
