package com.mindloop.campus.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateInterventionRequest(
        @NotNull Long alertId,
        @NotBlank @Size(max = 2000) String description,
        @Size(max = 2000) String nextStep
) {
}
