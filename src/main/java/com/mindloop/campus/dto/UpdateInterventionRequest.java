package com.mindloop.campus.dto;

import jakarta.validation.constraints.Size;

public record UpdateInterventionRequest(
        @Size(max = 2000) String description,
        @Size(max = 2000) String nextStep
) {
}
